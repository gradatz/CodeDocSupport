package com.grit.ideaplugins.jdoclink

import com.intellij.openapi.application.WriteAction
import com.intellij.psi.PsiDocumentManager
import com.intellij.testFramework.LightProjectDescriptor
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class MavenModuleAnalyzerTest : BasePlatformTestCase() {
    override fun getProjectDescriptor(): LightProjectDescriptor = LightProjectDescriptor()
    fun testDirectCoordinatesTakePrecedenceOverParent() {
        myFixture.addFileToProject("pom.xml", """
            <project><parent><groupId>parent.group</groupId><artifactId>parent</artifactId></parent>
            <groupId>direct.group</groupId><artifactId>child</artifactId></project>
        """.trimIndent())
        val source = myFixture.addFileToProject("Example.java", "class Example {}")
        assertEquals("direct.group/child", MavenModuleAnalyzer().findMavenModulePath(source))
    }

    fun testInheritedCoordinates() {
        myFixture.addFileToProject("pom.xml", """
            <project><parent><groupId>parent.group</groupId><artifactId>parent</artifactId></parent>
            <artifactId>child</artifactId></project>
        """.trimIndent())
        val source = myFixture.addFileToProject("Example.java", "class Example {}")
        assertEquals("parent.group/parent/child", MavenModuleAnalyzer().findMavenModulePath(source))
    }

    fun testMissingPom() {
        val source = myFixture.addFileToProject("Example.java", "class Example {}")
        assertEquals("", MavenModuleAnalyzer().findMavenModulePath(source))
    }

    fun testMissingArtifact() {
        myFixture.addFileToProject("pom.xml", "<project><groupId>example</groupId></project>")
        val source = myFixture.addFileToProject("Example.java", "class Example {}")
        assertEquals("", MavenModuleAnalyzer().findMavenModulePath(source))
    }

    fun testCachedPathTracksPomChanges() {
        val source = myFixture.addFileToProject("Example.java", "class Example {}")
        val analyzer = MavenModuleAnalyzer()

        val pom = myFixture.addFileToProject("pom.xml", "<project><groupId>example</groupId><artifactId>first</artifactId></project>")
        val first = analyzer.findMavenModulePath(source)
        assertEquals("example/first", first)
        assertSame(first, MavenModuleAnalyzer().findMavenModulePath(source))

        WriteAction.run<RuntimeException> {
            val manager = PsiDocumentManager.getInstance(project)
            val document = manager.getDocument(pom)!!
            document.setText("<project><groupId>example</groupId><artifactId>second</artifactId></project>")
            manager.commitDocument(document)
        }
        assertEquals("example/second", analyzer.findMavenModulePath(source))

        WriteAction.run<RuntimeException> { pom.virtualFile.delete(this) }
        assertEquals("", analyzer.findMavenModulePath(source))
    }
}
