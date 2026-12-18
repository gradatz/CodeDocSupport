package com.grit.ideaplugins.jdoclink

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class LegacyLinkInspectionTest : BasePlatformTestCase() {
    fun testDetection() {
        myFixture.enableInspections(LegacyLinkInspection())
        myFixture.configureByText("links.md", """
            Before <warning descr="Legacy JDoc link"><jdoc://[at.compass[<fbgb].fbgb-webapp]/example.Target></warning> and <warning descr="Legacy JDoc link"><jdoc://[g[<p].a]/example.Target#method(int)></warning> after.

            `<jdoc://[g[<p].a]/example.Target>`

            ```
            <jdoc://[g[<p].a]/example.Target>
            ```

            <jdoc://g/p/a/example.<error descr="Cannot resolve class 'Target'">Target</error>>
            <jdoc://[[<p].a]/example.Target>
            <jdoc://[g[<].a]/example.Target>
            <jdoc://[g[<p].]/example.Target>
            <jdoc://[g[<p].a]/>
            <jdoc://[g[<p].a]/example.Target
        """.trimIndent())
        myFixture.checkHighlighting(true, false, false)
    }

    fun testNonMarkdown() {
        myFixture.enableInspections(LegacyLinkInspection())
        myFixture.configureByText("links.txt", "<jdoc://[g[<p].a]/example.Target>")
        assertTrue(myFixture.doHighlighting().none { it.description == "Legacy JDoc link" })
    }

    fun testConversion() {
        myFixture.enableInspections(LegacyLinkInspection())
        val old = "<jdoc://[at.compass[<fbgb].fbgb-webapp]/at.compass.fbgb.interceptor.easy.EasyServiceStatusInterceptor>"
        val converted = "<jdoc://at.compass/fbgb/fbgb-webapp/at.compass.fbgb.interceptor.easy.EasyServiceStatusInterceptor>"
        myFixture.configureByText("links.md", "Before $old after")
        myFixture.editor.caretModel.moveToOffset(10)
        myFixture.doHighlighting()
        myFixture.launchAction(myFixture.findSingleIntention("Convert legacy JDoc link"))
        myFixture.checkResult("Before $converted after")
        assertTrue(myFixture.doHighlighting().any { it.description == "Cannot resolve class 'EasyServiceStatusInterceptor'" })
    }

    fun testMemberConversion() {
        myFixture.enableInspections(LegacyLinkInspection())
        myFixture.configureByText("links.md", "<jdoc://[g[<p].a]/example.Target#method(java.lang.String,int[],long...)> and <jdoc://[g[<p].a]/example.Other>")
        myFixture.editor.caretModel.moveToOffset(5)
        myFixture.doHighlighting()
        myFixture.launchAction(myFixture.findSingleIntention("Convert legacy JDoc link"))
        myFixture.checkResult("<jdoc://g/p/a/example.Target#method(java.lang.String,int[],long...)> and <jdoc://[g[<p].a]/example.Other>")
    }
}
