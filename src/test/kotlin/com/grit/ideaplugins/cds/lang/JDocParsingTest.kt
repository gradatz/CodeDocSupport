package com.grit.ideaplugins.cds.lang

import com.intellij.testFramework.ParsingTestCase
import org.junit.Ignore

@Ignore // todo fix
class JDocParsingTest : ParsingTestCase("", "jdoc", JDocParserDefinition()) {
    override fun getTestDataPath(): String = "src/test/resources/parsingTestData"
    override fun includeRanges(): Boolean = false

    fun testCompleteLink() {
        doTest(true)
    }

    fun testWildcardModule() {
        doTest(true)
    }

    fun testFieldReference() {
        doTest(true)
    }

    fun testBareClassReference() {
        doTest(true)
    }

    fun testParentPomCoordinates() {
        doTest(true)
    }

    fun testArrayParameters() {
        doTest(true)
    }

    fun testUnenclosedLink() {
        doTest(true)
    }
}
