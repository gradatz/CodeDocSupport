package com.grit.ideaplugins.jdoclink.lang

import com.grit.ideaplugins.jdoclink.lang.lexer.JDocLexerAdapter
import com.grit.ideaplugins.jdoclink.lang.parser.JDocParser
import com.grit.ideaplugins.jdoclink.lang.psi.JDocFile
import com.grit.ideaplugins.jdoclink.lang.psi.JDocFileElementType
import com.grit.ideaplugins.jdoclink.lang.psi.JDocTypes
import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet

class JDocParserDefinition : ParserDefinition {
    override fun createLexer(project: Project?): Lexer = JDocLexerAdapter()
    override fun createParser(project: Project?): PsiParser = JDocParser()
    override fun getFileNodeType(): IFileElementType = JDocFileElementType.INSTANCE
    override fun getWhitespaceTokens(): TokenSet = TokenSet.create(TokenType.WHITE_SPACE)
    override fun getCommentTokens(): TokenSet = TokenSet.EMPTY
    override fun getStringLiteralElements(): TokenSet = TokenSet.EMPTY
    override fun createElement(node: ASTNode): PsiElement = JDocTypes.Factory.createElement(node)
    override fun createFile(viewProvider: FileViewProvider): PsiFile = JDocFile(viewProvider)
}
