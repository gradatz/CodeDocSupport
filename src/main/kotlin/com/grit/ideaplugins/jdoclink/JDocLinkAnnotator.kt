package com.grit.ideaplugins.jdoclink

import com.grit.ideaplugins.jdoclink.lang.parseLink
import com.grit.ideaplugins.jdoclink.lang.psi.*
import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.CodeInsightColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownAutoLink
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownWrappedAutoLink


/** Applies JDocLink syntax and error highlighting inside Markdown autolinks. */
class JDocLinkAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        when (element) {
            is MarkdownAutoLink -> annotateUnknownSymbols(element, holder)
            is MarkdownWrappedAutoLink -> annotateReference(element, holder)
        }
    }


    /** Annotate symbols which cannot be resolved */
    private fun annotateUnknownSymbols(element: MarkdownAutoLink, holder: AnnotationHolder) {
        for (reference in element.references) {
            val kind = when (reference) {
                is JDocClassReference -> if (reference.isUnresolved()) "class" else continue
                is JDocMemberReference -> if (reference.isUnresolved()) "member" else continue
                else -> continue
            }
            val name = reference.rangeInElement.substring(element.text)
            holder.newAnnotation(HighlightSeverity.ERROR, "Cannot resolve $kind '$name'")
                .range(reference.rangeInElement.shiftRight(element.textRange.startOffset))
                .textAttributes(CodeInsightColors.WRONG_REFERENCES_ATTRIBUTES)
                .create()
        }
    }

    /** Annotate links to highlight package/class/member parts */
    private fun annotateReference(element: MarkdownWrappedAutoLink, holder: AnnotationHolder) {

        val psiFile = parseLink(element) ?: return
        val offset = element.textRange.startOffset

        addAnnotation(holder, offset, psiFile, JDocSchemePart::class.java, DefaultLanguageHighlighterColors.KEYWORD)
        addAnnotation(holder, offset, psiFile, JDocModuleSpec::class.java, DefaultLanguageHighlighterColors.CONSTANT)
        addAnnotation(holder, offset, psiFile, JDocClassSpec::class.java, JavaHighlightingColors.CLASS_NAME_ATTRIBUTES)
        addAnnotation(holder, offset, psiFile, JDocMemberName::class.java, JavaHighlightingColors.METHOD_DECLARATION_ATTRIBUTES)
        addAnnotation(holder, offset, psiFile, JDocParamType::class.java, JavaHighlightingColors.CLASS_NAME_ATTRIBUTES)
    }

    private fun addAnnotation(holder: AnnotationHolder, offset: Int, psiFile: PsiFile, type: Class<out PsiElement>, attr: TextAttributesKey) {
        PsiTreeUtil
            .findChildrenOfType(psiFile, type)
            .forEach {
                holder.newSilentAnnotation(HighlightSeverity.TEXT_ATTRIBUTES)
                    .textAttributes(attr)
                    .range(it.textRange.shiftRight(offset))
                    .create()
            }
    }

}
