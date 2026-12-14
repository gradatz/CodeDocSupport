package com.grit.ideaplugins.cds.lang

import com.grit.ideaplugins.cds.lang.lexer.JDocLexerAdapter
import com.intellij.lexer.Lexer
import com.intellij.testFramework.LexerTestCase
import org.junit.Ignore

@Ignore // todo fix
class JDocLexerTest : LexerTestCase() {
    override fun createLexer(): Lexer = JDocLexerAdapter()
    override fun getDirPath(): String = ""

    fun testFullLink() {
        doTest(
            "<jdoc://[org.example.core]/com.example.service.UserService#findUser(java.lang.String,int)>",
            """
            JDocTokenType.< ('<')
            JDocTokenType.jdoc:// ('jdoc://')
            JDocTokenType.[ ('[')
            JDocTokenType.IDENTIFIER ('org')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('example')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('core')
            JDocTokenType.] (']')
            JDocTokenType./ ('/')
            JDocTokenType.IDENTIFIER ('com')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('example')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('service')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('UserService')
            JDocTokenType.# ('#')
            JDocTokenType.IDENTIFIER ('findUser')
            JDocTokenType.( ('(')
            JDocTokenType.IDENTIFIER ('java')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('lang')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('String')
            JDocTokenType., (',')
            JDocTokenType.IDENTIFIER ('int')
            JDocTokenType.) (')')
            JDocTokenType.> ('>')
            """.trimIndent()
        )
    }

    fun testWildcardModule() {
        doTest(
            "<jdoc://.../com.example.Foo>",
            """
            JDocTokenType.< ('<')
            JDocTokenType.jdoc:// ('jdoc://')
            JDocTokenType.... ('...')
            JDocTokenType./ ('/')
            JDocTokenType.IDENTIFIER ('com')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('example')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('Foo')
            JDocTokenType.> ('>')
            """.trimIndent()
        )
    }

    fun testParentPomCoordinates() {
        doTest(
            "[parentGroupId[~parentArtifactId].artifactId]",
            """
            JDocTokenType.[ ('[')
            JDocTokenType.IDENTIFIER ('parentGroupId')
            JDocTokenType.[ ('[')
            JDocTokenType.~ ('~')
            JDocTokenType.IDENTIFIER ('parentArtifactId')
            JDocTokenType.] (']')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('artifactId')
            JDocTokenType.] (']')
            """.trimIndent()
        )
    }

    fun testArrayParameters() {
        doTest(
            "<jdoc://[mod]/com.example.Service#process(java.lang.String[])>",
            """
            JDocTokenType.< ('<')
            JDocTokenType.jdoc:// ('jdoc://')
            JDocTokenType.[ ('[')
            JDocTokenType.IDENTIFIER ('mod')
            JDocTokenType.] (']')
            JDocTokenType./ ('/')
            JDocTokenType.IDENTIFIER ('com')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('example')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('Service')
            JDocTokenType.# ('#')
            JDocTokenType.IDENTIFIER ('process')
            JDocTokenType.( ('(')
            JDocTokenType.IDENTIFIER ('java')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('lang')
            JDocTokenType.. ('.')
            JDocTokenType.IDENTIFIER ('String')
            JDocTokenType.[ ('[')
            JDocTokenType.] (']')
            JDocTokenType.) (')')
            JDocTokenType.> ('>')
            """.trimIndent()
        )
    }
}
