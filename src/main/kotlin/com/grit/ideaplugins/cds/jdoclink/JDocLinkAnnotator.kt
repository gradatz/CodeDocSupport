package com.grit.ideaplugins.cds.jdoclink

import com.grit.ideaplugins.cds.lang.lexer.JDocLexerAdapter
import com.grit.ideaplugins.cds.lang.psi.JDocTypes
import com.grit.ideaplugins.cds.lang.psi.JDocTypes.*
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.CodeInsightColors
import com.intellij.openapi.util.TextRange
import com.intellij.polySymbols.PolySymbolNameSegment
import com.intellij.psi.PsiElement
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownAutoLink
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownParagraph
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownWrappedAutoLink

private val JDOC_PATTERN = Regex("<jdoc://[^>]+>")

/** Applies JDocLink syntax and error highlighting inside Markdown paragraphs. */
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
        // todo umbauen: Parser verwenden
        val paragraphStart = element.textRange.startOffset
        val text = element.text

        for (match in JDOC_PATTERN.findAll(text)) {
            val linkStart = paragraphStart + match.range.first
            val lexer = JDocLexerAdapter()
            lexer.start(match.value)
            var section = Section.MODULE

            while (lexer.tokenType != null) {
                val type = lexer.tokenType
                val attr = when (type) {
                    SCHEME -> DefaultLanguageHighlighterColors.KEYWORD
                    LT, GT, SLASH, HASH -> DefaultLanguageHighlighterColors.OPERATION_SIGN
                    LPAREN, RPAREN -> DefaultLanguageHighlighterColors.PARENTHESES
                    LBRACKET, RBRACKET -> DefaultLanguageHighlighterColors.BRACKETS
                    COMMA -> DefaultLanguageHighlighterColors.COMMA
                    IDENTIFIER, DOT, TILDE, WILDCARD -> when (section) {
                        Section.MODULE -> DefaultLanguageHighlighterColors.CONSTANT
                        Section.CLASS -> DefaultLanguageHighlighterColors.CLASS_NAME
                        Section.MEMBER -> DefaultLanguageHighlighterColors.INSTANCE_METHOD
                        Section.PARAMETER -> DefaultLanguageHighlighterColors.PARAMETER
                    }

                    else -> null
                }
                if (attr != null && lexer.tokenStart >= 0 && lexer.tokenEnd > lexer.tokenStart &&
                    lexer.tokenEnd <= match.value.length
                ) {
                    holder.newAnnotation(HighlightSeverity.TEXT_ATTRIBUTES, "")
                        .textAttributes(attr)
                        .range(TextRange(linkStart + lexer.tokenStart, linkStart + lexer.tokenEnd))
                        .create()
                }
                when (type) {
                    SCHEME -> section = Section.MODULE
                    SLASH -> if (section == Section.MODULE) section = Section.CLASS
                    HASH -> section = Section.MEMBER
                    LPAREN -> section = Section.PARAMETER
                    RPAREN -> section = Section.MEMBER
                }
                lexer.advance()
            }
        }
    }

    private enum class Section { MODULE, CLASS, MEMBER, PARAMETER }
}
