package com.grit.ideaplugins.jdoclink

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class JDocLinkHighlightingTest : BasePlatformTestCase() {
    fun testUnresolvedClassAndMember() {
        myFixture.addFileToProject("example/Target.java", "package example; public class Target { public int field; public void method(int value) {} public void method(String value) {} }")
        myFixture.configureByText(
            "links.md", """
            <jdoc://example.<error descr="Cannot resolve class 'Missing'">Missing</error>#method()>
            <jdoc://example.Target#<error descr="Cannot resolve member 'missing'">missing</error>>
            <jdoc://example.Target#<error descr="Cannot resolve member 'method'">method</error>()>
            <jdoc://example.Target>
            <jdoc://example.Target#field>
            <jdoc://example.Target#method>
            <jdoc://example.Target#method(int)>
            `<jdoc://example.Missing#missing>`
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }
}
