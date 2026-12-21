package com.grit.ideaplugins.jdoclink

import com.intellij.psi.PsiJavaFile
import com.intellij.psi.PsiReference
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.LocalSearchScope
import com.intellij.psi.search.searches.MethodReferencesSearch
import com.intellij.psi.search.searches.ReferencesSearch
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.Processor

class JDocMemberReferencesSearchTest : BasePlatformTestCase() {
    fun testFindUsagesForKotlinMethod() {
        myFixture.addFileToProject("example/Foo.kt", "package example\nclass Foo { fun r<caret>un() {} }")
        val markdown = myFixture.addFileToProject("doc.md", "<jdoc://example.Foo#run()>")
        myFixture.configureFromExistingVirtualFile(myFixture.findFileInTempDir("example/Foo.kt"))
        val usages = myFixture.findUsages(myFixture.elementAtCaret)
        assertTrue(usages.any { it.element?.containingFile == markdown })
    }

    fun testMethodReferencesSearch() {
        val javaFile = myFixture.addFileToProject("example/Foo.java", "package example; public class Foo { public void run() {} }") as PsiJavaFile
        val method = javaFile.classes.single().findMethodsByName("run", false).single()
        val markdown = myFixture.addFileToProject("doc.md", "<jdoc://example.Foo#run()>")
        val references = MethodReferencesSearch.search(method, GlobalSearchScope.projectScope(project), true).findAll()
        assertTrue(references.any { it.element.containingFile == markdown })
    }

    fun testMethodWithTypedParameterReferencesSearch() {
        val javaFile = myFixture.addFileToProject("example/SampleClass.java",
            """
                package example; 
                public class SampleClass<CS extends CharSequence> {            
                    public void takeGenericArgument(CS genericArgument) {}
                }
            """) as PsiJavaFile
        val method = javaFile.classes.single().findMethodsByName("takeGenericArgument", false).single()
        val markdown = myFixture.addFileToProject("doc.md", "<jdoc://example.SampleClass#takeGenericArgument(CS)>")
        val references = MethodReferencesSearch.search(method, GlobalSearchScope.projectScope(project), true).findAll()
        assertTrue(references.any { it.element.containingFile == markdown })
    }

    fun testFindUsagesForMethod() {
        myFixture.addFileToProject("example/Foo.java", "package example; public class Foo { public void r<caret>un() {} }")
        val markdown = myFixture.addFileToProject("doc.md", "<jdoc://example.Foo#run()>")
        myFixture.configureFromExistingVirtualFile(myFixture.findFileInTempDir("example/Foo.java"))

        val usages = myFixture.findUsages(myFixture.elementAtCaret)
        assertTrue(usages.any { it.element?.containingFile == markdown })
    }

    fun testFindsMemberReferencesInMarkdown() {
        val javaFile = myFixture.addFileToProject("src/example/Foo.java", "package example; public class Foo { public void run() {} }")
        val clazz = (javaFile as PsiJavaFile).classes.single()
        val method = clazz.findMethodsByName("run", false).single()
        val markdown = myFixture.addFileToProject("doc.md", "Before <jdoc://example.Foo#run()> after")

        val references = ReferencesSearch.search(method, GlobalSearchScope.projectScope(project)).findAll()
            .filterIsInstance<JDocMemberReference>()
        assertEquals(1, references.size)
        assertEquals(markdown, references.single().element.containingFile)
    }

    fun testScopesAndResolution() {
        val javaFile = myFixture.addFileToProject("example/Foo.java", """
            package example; public class Foo {
              public void run() {} public void run(int x) {} public int value;
            }
        """.trimIndent()) as PsiJavaFile
        myFixture.addFileToProject("example/Other.java", "package example; public class Other { public void run() {} }")
        val inside = myFixture.addFileToProject("inside.md", """
            <jdoc://example.Foo#run()> <jdoc://example.Foo#run(int)>
            <jdoc://example.Foo#run> <jdoc://example.Other#run()>
            <jdoc://example.Missing#run()> <https://example.com/run> `<jdoc://example.Foo#run()>`
            <jdoc://example.Foo#value> <jdoc://example.Foo#run()>
        """.trimIndent())
        myFixture.addFileToProject("outside.md", "<jdoc://example.Foo#run()>")
        val clazz = javaFile.classes.single()
        val method = clazz.findMethodsByName("run", false).single { it.parameterList.parametersCount == 0 }
        val field = clazz.findFieldByName("value", false)!!
        val scope = LocalSearchScope(inside)
        val matches = ReferencesSearch.search(method, scope).findAll().filterIsInstance<JDocMemberReference>()
        assertEquals(2, matches.size)
        assertEquals(2, matches.map { it.element.textRange }.distinct().size)
        assertEquals(1, ReferencesSearch.search(field, scope).findAll().filterIsInstance<JDocMemberReference>().size)
        assertEquals(3, ReferencesSearch.search(method, GlobalSearchScope.projectScope(project)).findAll()
            .filterIsInstance<JDocMemberReference>().size)
    }

    fun testConsumerCanStop() {
        val javaFile = myFixture.addFileToProject("example/Foo.java", "package example; public class Foo { public int value; }") as PsiJavaFile
        val field = javaFile.classes.single().findFieldByName("value", false)!!
        val markdown = myFixture.addFileToProject("doc.md", "<jdoc://example.Foo#value> <jdoc://example.Foo#value>")
        var count = 0
        val completed = ReferencesSearch.search(field, LocalSearchScope(markdown)).forEach(Processor {
            count++
            false
        })
        assertFalse(completed)
        assertEquals(1, count)
    }

    fun testFallbackWithoutIndexedCandidates() {
        val javaFile = myFixture.addFileToProject("example/Foo.java", "package example; public class Foo { public int value; }") as PsiJavaFile
        val field = javaFile.classes.single().findFieldByName("value", false)!!
        val first = myFixture.addFileToProject("first.md", "<jdoc://example.Foo#value>")
        val second = myFixture.addFileToProject("second.md", "<jdoc://example.Foo#value>")
        val found = mutableListOf<PsiReference>()
        JDocMemberReferencesSearch().process(
            ReferencesSearch.SearchParameters(field, GlobalSearchScope.projectScope(project), false),
            Processor { found.add(it); true }, false
        )
        assertEquals(setOf(first, second), found.map { it.element.containingFile }.toSet())
        assertEquals(2, found.size)
    }
}
