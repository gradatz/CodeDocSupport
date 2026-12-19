package com.grit.ideaplugins.jdoclink

import com.intellij.psi.PsiJavaFile
import com.intellij.refactoring.rename.RenameProcessor
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class JDocMemberRenameTest : BasePlatformTestCase() {
    fun testRenameMethod() {
        val javaFile = myFixture.addFileToProject("example/Foo.java", """
            package example; public class Foo { public void run() {} public void run(int x) {} }
        """.trimIndent()) as PsiJavaFile
        myFixture.addFileToProject("example/Other.java", "package example; public class Other { public void run() {} }")
        val markdown = myFixture.addFileToProject("doc.md", """
            Before <jdoc://example.Foo#run()> and <jdoc://example.Foo#run()> after.
            <jdoc://example.Foo#run(int)> <jdoc://example.Foo#run>
            <jdoc://example.Other#run()> <jdoc://example.Missing#run()>
            `<jdoc://example.Foo#run()>` <https://example.com/run>
        """.trimIndent())
        val method = javaFile.classes.single().findMethodsByName("run", false).single { it.parameterList.parametersCount == 0 }
        RenameProcessor(project, method, "execute", false, false).run()
        assertEquals("""
            Before <jdoc://example.Foo#execute()> and <jdoc://example.Foo#execute()> after.
            <jdoc://example.Foo#run(int)> <jdoc://example.Foo#run>
            <jdoc://example.Other#run()> <jdoc://example.Missing#run()>
            `<jdoc://example.Foo#run()>` <https://example.com/run>
        """.trimIndent(), markdown.text)
    }

    fun testRenameField() {
        val javaFile = myFixture.addFileToProject("example/Foo.java", "package example; public class Foo { public int value; }") as PsiJavaFile
        val markdown = myFixture.addFileToProject("doc.md", "Before <jdoc://example.Foo#value> after")
        val field = javaFile.classes.single().findFieldByName("value", false)!!
        RenameProcessor(project, field, "amount", false, false).run()
        assertEquals("Before <jdoc://example.Foo#amount> after", markdown.text)
    }

    fun testPrivateFieldDoesNotRenameOutOfScopeMarkdown() {
        val javaFile = myFixture.addFileToProject("example/Foo.java", "package example; public class Foo { private int value; }") as PsiJavaFile
        val markdown = myFixture.addFileToProject("doc.md", "<jdoc://example.Foo#value>")
        val field = javaFile.classes.single().findFieldByName("value", false)!!
        RenameProcessor(project, field, "amount", false, false).run()
        assertEquals("<jdoc://example.Foo#value>", markdown.text)
    }
}
