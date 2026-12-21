package com.grit.ideaplugins.jdoclink

import com.grit.ideaplugins.jdoclink.lang.JDocParserDefinition
import com.intellij.platform.testFramework.core.FileComparisonFailedError
import com.intellij.testFramework.ParsingTestCase

class JDocParserTest : ParsingTestCase("", "jdoc", JDocParserDefinition()) {
    override fun getTestDataPath(): String = "src/test/resources/parsingTestData"

    fun testCompleteLink() = doTest(true)
    fun testBareClassReference() = doTest(true)
    fun testFieldReference() = doTest(true)
    fun testArrayParameters() = doTest(true)
    fun testParentPomCoordinates() = doTest(true)
    fun testUnenclosedLink() = doTest(true)
    fun testWildcardModule() = doTest(true)
    fun testMalformedLink() = doTest(true)
    fun testDirectModulePomCoordinates() = doTest(true)
    fun testArtifactIdOnlyReference() = doTest(true)
}
