package com.grit.ideaplugins.jdoclink

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import org.intellij.plugins.markdown.lang.psi.MarkdownElementVisitor
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownParagraph

private const val IDENTIFIER = "[\\p{L}\\p{N}_$][\\p{L}\\p{N}_$-]*"
private const val QUALIFIED = "$IDENTIFIER(?:\\.$IDENTIFIER)*"
private const val PARAMETER = "$QUALIFIED(?:\\[\\]|\\.\\.\\.)*"
private val LEGACY_LINK = Regex(
    "<jdoc://\\[($QUALIFIED)\\[~($IDENTIFIER)]\\.($IDENTIFIER)]/" +
        "$QUALIFIED(?:#$IDENTIFIER(?:\\((?:$PARAMETER(?:,$PARAMETER)*)?\\))?)?>"
)

/** Detects legacy JDoc links in Markdown files and provides a quick fix for converting them to the new format. */
class LegacyLinkInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor = object : MarkdownElementVisitor() {
        override fun visitParagraph(paragraph: MarkdownParagraph) {
            for (match in LEGACY_LINK.findAll(paragraph.text)) {
                val range = TextRange(match.range.first, match.range.last + 1)
                if (!overlapsCode(paragraph, range)) {
                    holder.registerProblem(
                        paragraph,
                        "Legacy JDoc link",
                        ProblemHighlightType.GENERIC_ERROR_OR_WARNING,
                        range,
                        ConvertLinkQuickFix())
                }
            }
        }
    }
}

private class ConvertLinkQuickFix : LocalQuickFix {

    override fun getFamilyName(): String = "Convert link to modern format"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val paragraph = descriptor.psiElement as? MarkdownParagraph ?: return
        val relativeRange = descriptor.textRangeInElement ?: return
        val range = relativeRange.shiftRight(paragraph.textRange.startOffset)
        if (relativeRange.startOffset < 0 || relativeRange.endOffset > paragraph.textLength || overlapsCode(paragraph, relativeRange)) return
        val oldText = relativeRange.substring(paragraph.text)
        val match = LEGACY_LINK.matchEntire(oldText) ?: return

        val document = PsiDocumentManager.getInstance(project).getDocument(paragraph.containingFile) ?: return
        if (range.endOffset > document.textLength || document.getText(range) != oldText) return
        val suffix = oldText.substring(match.groups[3]!!.range.last + 2)
        val replacement = "<jdoc://${match.groupValues[1]}/${match.groupValues[2]}/${match.groupValues[3]}$suffix"
        document.replaceString(range.startOffset, range.endOffset, replacement)
    }
}

/** Verify if the range of the link is inside an inline code span. */
private fun overlapsCode(element: PsiElement, range: TextRange): Boolean {
    if (element is MarkdownParagraph) {
        return element.children.any { overlapsCode(it, range) }
    }
    val paragraph = generateSequence(element.parent) { it.parent }.filterIsInstance<MarkdownParagraph>().first()
    val elementRange = element.textRange.shiftLeft(paragraph.textRange.startOffset)
    if (!elementRange.intersectsStrict(range)) return false
    val type = element.node.elementType.toString()
    if (type.contains("CODE_SPAN") || type.contains("CODE_FENCE") || type.contains("CODE_BLOCK")) return true
    return element.children.any { overlapsCode(it, range) }
}
