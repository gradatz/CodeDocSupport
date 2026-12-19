package com.grit.ideaplugins.jdoclink

import com.intellij.openapi.application.WriteAction
import com.intellij.psi.PsiDocumentManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.junit.Ignore

class MavenModuleAnalyzerTest : BasePlatformTestCase() {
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
