package com.grit.ideaplugins.jdoclink

import com.intellij.psi.PsiElement
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiManager
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.refactoring.PackageWrapper
import com.intellij.refactoring.move.moveClassesOrPackages.AutocreatingSingleSourceRootMoveDestination
import com.intellij.refactoring.move.moveClassesOrPackages.MoveClassesOrPackagesProcessor
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.intellij.plugins.markdown.lang.MarkdownElementTypes
import org.intellij.plugins.markdown.lang.psi.impl.MarkdownAutoLink

class JDocLinkReferenceTest : BasePlatformTestCase() {
    fun testNavigationAndRename() {
        myFixture.addFileToProject("example/Target.java", "package example; public class Target { public void method() {} }")
        val text = "<jdoc://example.Target#method()>"
        myFixture.configureByText("links.md", text)
        val clazz = myFixture.file.findReferenceAt(text.indexOf("Target"))?.resolve()
        val method = myFixture.file.findReferenceAt(text.indexOf("method"))?.resolve()
        assertTrue("class target: $clazz", clazz is PsiClass && clazz.name == "Target")
        assertTrue("member target: $method", method is PsiMethod && method.name == "method")
        assertNull(myFixture.file.findReferenceAt(text.indexOf("jdoc"))?.resolve())
        myFixture.renameElement(method!!, "renamed")
        assertEquals("<jdoc://example.Target#renamed()>", myFixture.file.text)
        myFixture.renameElement(clazz!!, "Renamed")
        assertEquals("<jdoc://example.Renamed#renamed()>", myFixture.file.text)
    }

    fun testMoveClass() {
        myFixture.addFileToProject("example/Target.java", "package example; public class Target {}")
        val text = "<jdoc://example.Target>"
        myFixture.configureByText("links.md", text)
        val clazz = myFixture.file.findReferenceAt(text.indexOf("Target"))!!.resolve() as PsiClass
        val destination = AutocreatingSingleSourceRootMoveDestination(
            PackageWrapper(PsiManager.getInstance(project), "destination"), myFixture.tempDirFixture.findOrCreateDir("")
        )
        MoveClassesOrPackagesProcessor(project, arrayOf<PsiElement>(clazz), destination, false, false, null).run()
        assertEquals("<jdoc://destination.Target>", myFixture.file.text)
    }
    fun testJdocSuppressesWebReference() {
        myFixture.configureByText("links.md", "<jdoc://example.Missing#member>\n\n<jdoc://?>\n\n<https://example.com>\n\n`<jdoc://example.Missing>`")
        val links = PsiTreeUtil.findChildrenOfType(myFixture.file, MarkdownAutoLink::class.java).toList()
        val code = links.single { PsiTreeUtil.findFirstParent(it) { parent -> parent.node?.elementType == MarkdownElementTypes.CODE_SPAN } != null }
        assertTrue(code.references.none { it is JDocClassReference || it is JDocMemberReference || it?.javaClass?.simpleName == "JDocWebSuppressionReference" })
        val jdoc = links.filter { it !== code && it.text.startsWith("jdoc://") }
        assertEquals(2, jdoc.size)
        jdoc.forEach { link ->
            assertTrue(link.references.none { it?.javaClass?.simpleName == "WebReference" })
            assertTrue(link.references.any { it?.isSoft == true && it.rangeInElement.length == link.textLength })
        }
        val normal = links.single { it.text.startsWith("https://") }
        assertTrue(normal.references.any { it?.javaClass?.simpleName == "WebReference" })
    }
}