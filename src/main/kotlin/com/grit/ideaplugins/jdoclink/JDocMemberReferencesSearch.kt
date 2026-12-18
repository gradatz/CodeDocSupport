package com.grit.ideaplugins.jdoclink

import com.intellij.openapi.application.QueryExecutorBase
import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.*
import com.intellij.psi.search.*
import com.intellij.psi.search.searches.ReferencesSearch
import com.intellij.util.Processor
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownAutoLink

class JDocMemberReferencesSearch : QueryExecutorBase<PsiReference, ReferencesSearch.SearchParameters>(true) {
    override fun processQuery(parameters: ReferencesSearch.SearchParameters, consumer: Processor<in PsiReference>) {
        process(parameters, consumer, true)
    }

    internal fun process(parameters: ReferencesSearch.SearchParameters, consumer: Processor<in PsiReference>, indexed: Boolean) {
        val target = parameters.elementToSearch
        if (target !is PsiMethod && target !is PsiField) return
        val name = (target as PsiNamedElement).name ?: return
        val scope = parameters.effectiveSearchScope
        val seen = mutableSetOf<Pair<PsiElement, TextRange>>()
        var stopped = false

        fun scan(root: PsiElement) {
            if (stopped) return
            root.accept(object : PsiRecursiveElementWalkingVisitor() {
                override fun visitElement(element: PsiElement) {
                    ProgressManager.checkCanceled()
                    if (element is MarkdownAutoLink) {
                        for (reference in element.references) {
                            if (reference is JDocMemberReference && reference.isReferenceTo(target) &&
                                seen.add(element to reference.rangeInElement) && !consumer.process(reference)) {
                                stopped = true
                                stopWalking()
                                return
                            }
                        }
                    }
                    super.visitElement(element)
                }
            })
        }

        when (scope) {
            is LocalSearchScope -> scope.scope.forEach { if (!stopped) scan(it) }
            is GlobalSearchScope -> {
                val project = target.project
                val fileType = FileTypeManager.getInstance().getFileTypeByFileName("example.md")
                val visited = mutableSetOf<VirtualFile>()
                val processFile = Processor<VirtualFile> { file ->
                    ProgressManager.checkCanceled()
                    if (file.fileType == fileType && visited.add(file)) {
                        PsiManager.getInstance(project).findFile(file)?.let { scan(it) }
                    }
                    !stopped
                }
                if (indexed) PsiSearchHelper.getInstance(project).processCandidateFilesForText(
                    scope, UsageSearchContext.ANY, true, name, processFile
                )
                if (!stopped) FileTypeIndex.processFiles(fileType, processFile, scope)
            }
        }
    }
}
