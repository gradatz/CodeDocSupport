package com.grit.ideaplugins.cds.jdoclink

import com.grit.ideaplugins.cds.MavenModuleAnalyzer
import com.grit.ideaplugins.cds.lang.JDocLanguage
import com.grit.ideaplugins.cds.lang.psi.JDocClassSpec
import com.grit.ideaplugins.cds.lang.psi.JDocMemberSpec
import com.grit.ideaplugins.cds.lang.psi.JDocModuleSpec
import com.intellij.openapi.util.TextRange
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.*
import com.intellij.psi.impl.PsiFileFactoryImpl
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.PsiShortNamesCache
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.TypeConversionUtil
import com.intellij.testFramework.LightVirtualFile
import com.intellij.util.ProcessingContext
import org.intellij.plugins.markdown.lang.MarkdownElementTypes
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownAutoLink
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownWrappedAutoLink
import java.nio.charset.StandardCharsets.UTF_8
import kotlin.jvm.java

/**
 * Contributes references from jdoc links in Markdown to their Java targets.
 * Enables Ctrl+Click navigation and automatic rename/move refactoring.
 */
class JDocLinkReferenceContributor : PsiReferenceContributor() {
    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            PlatformPatterns.psiElement(MarkdownAutoLink::class.java),
            JDocLinkReferenceProvider(), PsiReferenceRegistrar.HIGHER_PRIORITY
        )
    }
}

private class JDocLinkReferenceProvider : PsiReferenceProvider() {

    /** @param element the MarkdownAutoLink element */
    override fun getReferencesByElement(element: PsiElement, context: ProcessingContext): Array<PsiReference> {

        // check if pattern appeared in a code span
        val wrapper = element.parent as? MarkdownWrappedAutoLink ?: return PsiReference.EMPTY_ARRAY
        if (PsiTreeUtil.findFirstParent(wrapper) { it.node?.elementType == MarkdownElementTypes.CODE_SPAN } != null) return PsiReference.EMPTY_ARRAY

        // start/end of text:
        val text = wrapper.text
        if (!text.startsWith("<jdoc://") || !text.endsWith('>')) return PsiReference.EMPTY_ARRAY

        // make sure we are not inside a fraction of the full link:
        if (!element.text.startsWith("jdoc://")) return PsiReference.EMPTY_ARRAY

        return parseLinkText(wrapper, element).toTypedArray()
    }

    private fun parseLinkText(wrapper: PsiElement, element: PsiElement): List<PsiReference> {
        val virtualFile = LightVirtualFile("_", JDocLanguage, wrapper.text)
        virtualFile.charset = UTF_8
        val fileFactory = PsiFileFactoryImpl(PsiManager.getInstance(wrapper.project))
        val psiFile = fileFactory.trySetupPsiForFile(virtualFile, JDocLanguage, false, false) ?: return listOf()

        val refs = mutableListOf<PsiReference>()
        val moduleSpec = PsiTreeUtil.findChildOfType(psiFile, JDocModuleSpec::class.java)
        val classSpec = PsiTreeUtil.findChildOfType(psiFile, JDocClassSpec::class.java)

        classSpec?.let { cs ->
            refs.add(JDocClassReference(element, moduleSpec, cs, textRangeOfClass(cs, element)))

            val memberSpec = PsiTreeUtil.findChildOfType(psiFile, JDocMemberSpec::class.java)
            memberSpec?.let { refs.add(JDocMemberReference(element, moduleSpec, cs, it, textRangeOfMember(it, element))) }
        }

        return refs
    }

    /** TextRange must denote the simple name of the class only; otherwise in-place renaming would remove the package prefix */
    private fun textRangeOfClass(classSpec: JDocClassSpec, element: PsiElement): TextRange {
        val qualifiedName = classSpec.text
        val shortNameStart = qualifiedName.lastIndexOf('.') + 1
        val shortNameLength = qualifiedName.length - shortNameStart
        return TextRange.from(classSpec.startOffsetInParent - element.startOffsetInParent + shortNameStart, shortNameLength)
    }

    private fun textRangeOfMember(memberSpec: JDocMemberSpec, element: PsiElement): TextRange {
        val member = memberSpec.memberName
        return TextRange.from(
            memberSpec.startOffsetInParent - element.startOffsetInParent + member.startOffsetInParent,
            member.textLength)
    }
}


// ---------------------------------------------------------------------------

/** Reference to the Java class named in a jdoc link. Supports rename and move refactoring. */
class JDocClassReference(
    element: PsiElement,
    private val moduleSpec: JDocModuleSpec?,
    private val classSpec: JDocClassSpec,
    range: TextRange
) : PsiReferenceBase<PsiElement>(element, range, false) {

    override fun resolve(): PsiElement? = findClasses(moduleSpec, classSpec).singleOrNull()

    fun isUnresolved(): Boolean = findClasses(moduleSpec, classSpec).isEmpty()

    /** Called when the Java class is renamed — preserves the package prefix. */
    override fun handleElementRename(newElementName: String): PsiElement {
        val className = classSpec.text
        val lastDot = className.lastIndexOf('.')
        val newQualifiedName = if (lastDot >= 0) "${className.substring(0, lastDot + 1)}$newElementName" else newElementName
        replaceRangeText(this, newQualifiedName)
        return element
    }

    /** Called when the Java class is moved to another package. */
    override fun bindToElement(target: PsiElement): PsiElement {
        if (target is PsiClass) {
            val newName = target.qualifiedName ?: return element
            replaceRangeText(this, newName)
        }
        return element
    }

    override fun getVariants(): Array<Any> = emptyArray()

}


/** Reference to a Java method or field named in a jdoc link. Supports rename refactoring. */
class JDocMemberReference(
    element: PsiElement,
    private val moduleSpec: JDocModuleSpec?,
    private val classSpec: JDocClassSpec,
    private val memberSpec: JDocMemberSpec,
    range: TextRange,
) : PsiReferenceBase<PsiElement>(element, range, false) {

    override fun resolve(): PsiElement? = findMembers().singleOrNull()

    fun isUnresolved(): Boolean {
        val classes = findClasses(moduleSpec, classSpec)
        return classes.isNotEmpty() && classes.all { findMembers(it).isEmpty() }
    }

    private fun findMembers(): List<PsiElement> {
        val clazz = findClasses(moduleSpec, classSpec).singleOrNull() ?: return emptyList()
        return findMembers(clazz)
    }

    private fun findMembers(clazz: PsiClass): List<PsiElement> {
        val memberName = memberSpec.memberName.text
        val methods = clazz.findMethodsByName(memberName, true)

        // ref to a field or to a method without given params
        if (memberSpec.paramList == null) {
            return methods.toList() + listOfNotNull(clazz.findFieldByName(memberName, true))
        }

        // ref to a method: find matching method
        val params = memberSpec.paramList?.paramTypeList?.map { it.text } ?: emptyList()

        return methods.filter { candidate ->
            val candidateParams = candidate.parameterList.parameters
            candidateParams.size == params.size && candidateParams.indices.all { i ->
                TypeConversionUtil.erasure(candidateParams[i].type).canonicalText == params[i]
            }
        }
    }

    override fun handleElementRename(newElementName: String): PsiElement {
        replaceRangeText(this,newElementName)
        return element
    }

    override fun getVariants(): Array<Any> = emptyArray()

}

private fun replaceRangeText(ref: PsiReferenceBase<*>, newText: String) {
    val absoluteRange = ref.rangeInElement.shiftRight(ref.element.textRange.startOffset)
    val manager = PsiDocumentManager.getInstance(ref.element.project)
    val doc = manager.getDocument(ref.element.containingFile) ?: return
    manager.doPostponedOperationsAndUnblockDocument(doc)
    doc.replaceString(absoluteRange.startOffset, absoluteRange.endOffset, newText)
    manager.commitDocument(doc)
}


private fun findClasses(moduleSpec: JDocModuleSpec?, classSpec: JDocClassSpec): List<PsiClass> {
    val className = classSpec.text
    val project = classSpec.project
    val scope = GlobalSearchScope.allScope(project)

    val candidates = if ('.' in className)
        JavaPsiFacade.getInstance(project).findClasses(className, scope).toList()
    else
        PsiShortNamesCache.getInstance(project).getClassesByName(className, scope).toList()


    return if (moduleSpec == null) candidates else {
        val moduleId = moduleSpec.text
        val analyzer = MavenModuleAnalyzer()
        candidates.filter { analyzer.findMavenModulePath(it) == moduleId }
    }
}

