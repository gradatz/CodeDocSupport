package com.grit.ideaplugins.jdoclink

import com.intellij.openapi.module.Module
import com.intellij.openapi.module.ModuleUtil
import com.intellij.openapi.roots.ModuleRootManager
import com.intellij.openapi.util.Key
import com.intellij.openapi.util.ModificationTracker
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.findDocument
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiManager
import com.intellij.psi.util.CachedValue
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import com.intellij.psi.xml.XmlFile
import com.intellij.psi.xml.XmlTag
import com.intellij.psi.xml.XmlText

/** From an IntelliJ module, tries to locate the maven pom.xml to find out about the groupId and optionally parent.
 *  This information is needed if we want to provide cross-module links, but it cannot be derived from the maven dependencies by a maven plugin.
 *  Resolved coordinates are cached as long as the pom.xml is not modified.
 */
internal class MavenModuleAnalyzer {

    companion object {
        private val MODULE_PATH = Key.create<CachedValue<String>>("jdoclink.maven.module.path")
    }

    fun findMavenModulePath(element: PsiElement): String {
        val module = ModuleUtil.findModuleForPsiElement(element)
        module?.let {
            return CachedValuesManager
                .getManager(it.project)
                .getCachedValue(it, MODULE_PATH, MavenModuleAnalyzerCacheProvider(it), false)
                ?: ""
        }
        return ""
    }
}

private class MavenModuleAnalyzerCacheProvider(private val module: Module) : CachedValueProvider<String?> {

    override fun compute(): CachedValueProvider.Result<String?>? {
        return when (val pomFile = findPomFile(module)) {
            null -> CachedValueProvider.Result.create(null, ModificationTracker.NEVER_CHANGED)
            else -> CachedValueProvider.Result.create(readPomContents(module, pomFile) ?: module.name, pomFile, pomFile.findDocument())
        }
    }

    private fun findPomFile(module: Module): VirtualFile? {
        for (vf in ModuleRootManager.getInstance(module).contentRoots) {
            val pomFile = VfsUtil.findRelativeFile(vf, "pom.xml")
            if (pomFile != null) return pomFile
        }
        return null
    }

    /** Read the groupId or parent groupId/artifactId, and the artifactId from the pom */
    private fun readPomContents(module: Module, pomFile: VirtualFile): String? {
        val documentManager = PsiDocumentManager.getInstance(module.project)
        val psiManager = PsiManager.getInstance(module.project)

        val psiFile = documentManager.getPsiFile(psiManager.findViewProvider(pomFile)!!.document) as XmlFile

        val root = psiFile.rootTag
        return root?.let {
            val artifactId = textOf(it.findFirstSubTag("artifactId"))
            val groupId = textOf(it.findFirstSubTag("groupId"))
            val parentGroupId = textOf(it.findFirstSubTag("parent")?.findFirstSubTag("groupId"))
            val parentArtifactId = textOf(it.findFirstSubTag("parent")?.findFirstSubTag("artifactId"))

            if (artifactId == null) return ""
            return if (groupId != null) "${groupId}/${artifactId}" else "${parentGroupId}/${parentArtifactId}/${artifactId}"
        }
    }

    /** Extract the trimmed plain text inside an XmlTag */
    private fun textOf(tag: XmlTag?): String? = tag?.children?.joinToString("", "", "") { if (it is XmlText) it.text else "" }?.trim()

}



