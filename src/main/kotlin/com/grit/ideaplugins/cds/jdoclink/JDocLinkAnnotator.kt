package com.grit.ideaplugins.cds.jdoclink

import com.grit.ideaplugins.cds.lang.lexer.JDocLexerAdapter
import com.grit.ideaplugins.cds.lang.psi.JDocTypes
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownParagraph

private val JDOC_PATTERN = Regex("<jdoc://[^>]+>")

/** Applies JDocLink syntax highlighting inside Markdown paragraphs. */
class JDocLinkAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element !is MarkdownParagraph) return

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
                    JDocTypes.SCHEME -> DefaultLanguageHighlighterColors.KEYWORD
                    JDocTypes.LT, JDocTypes.GT, JDocTypes.SLASH, JDocTypes.HASH ->
                        DefaultLanguageHighlighterColors.OPERATION_SIGN
                    JDocTypes.LPAREN, JDocTypes.RPAREN -> DefaultLanguageHighlighterColors.PARENTHESES
                    JDocTypes.LBRACKET, JDocTypes.RBRACKET -> DefaultLanguageHighlighterColors.BRACKETS
                    JDocTypes.COMMA -> DefaultLanguageHighlighterColors.COMMA
                    JDocTypes.IDENTIFIER, JDocTypes.DOT, JDocTypes.TILDE, JDocTypes.WILDCARD -> when (section) {
                        Section.MODULE -> DefaultLanguageHighlighterColors.CONSTANT
                        Section.CLASS -> DefaultLanguageHighlighterColors.CLASS_NAME
                        Section.MEMBER -> DefaultLanguageHighlighterColors.INSTANCE_METHOD
                        Section.PARAMETER -> DefaultLanguageHighlighterColors.PARAMETER
                    }
                    else -> null
                }
                if (attr != null && lexer.tokenStart >= 0 && lexer.tokenEnd > lexer.tokenStart &&
                    lexer.tokenEnd <= match.value.length) {
                    holder.newAnnotation(HighlightSeverity.TEXT_ATTRIBUTES, "")
                        .textAttributes(attr)
                        .range(TextRange(linkStart + lexer.tokenStart, linkStart + lexer.tokenEnd))
                        .create()
                }
                when (type) {
                    JDocTypes.SCHEME -> section = Section.MODULE
                    JDocTypes.SLASH -> if (section == Section.MODULE) section = Section.CLASS
                    JDocTypes.HASH -> section = Section.MEMBER
                    JDocTypes.LPAREN -> section = Section.PARAMETER
                    JDocTypes.RPAREN -> section = Section.MEMBER
                }
                lexer.advance()
            }
        }
    }

    private enum class Section { MODULE, CLASS, MEMBER, PARAMETER }
}
