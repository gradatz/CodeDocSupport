package com.grit.ideaplugins.jdoclink

import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiJavaFile
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class JDocLinkProviderTest : BasePlatformTestCase() {
    private fun links(vararg elements: PsiElement): String? {
        val method = JDocLinkProvider::class.java.getDeclaredMethod(
            "getQualifiedName", Project::class.java, List::class.java, Editor::class.java, DataContext::class.java
        )
        method.isAccessible = true
        return method.invoke(JDocLinkProvider(), project, elements.toList(), null, DataContext.EMPTY_CONTEXT) as String?
    }

    fun testClassFieldAndMethodsWithMavenCoordinates() {
        myFixture.addFileToProject("pom.xml", "<project><groupId>example.group</groupId><artifactId>example-artifact</artifactId></project>")
        val file = myFixture.addFileToProject("example/Target.java", """
            package example;
            public class Target {
                public int value;
                public void run() {}
                public void run(int count, Target target) {}
            }
        """.trimIndent()) as PsiJavaFile
        val clazz = file.classes.single()

        assertEquals("<jdoc://example.group/example-artifact/example.Target>", links(clazz))
        assertEquals("<jdoc://example.group/example-artifact/example.Target#value>", links(clazz.fields.single()))
        assertEquals("<jdoc://example.group/example-artifact/example.Target#run()>", links(clazz.methods[0]))
        assertEquals("<jdoc://example.group/example-artifact/example.Target#run(int,example.Target)>", links(clazz.methods[1]))
    }

    fun testErasedGenericArrayAndVarargParameters() {
        val file = myFixture.addFileToProject("example/Target.java", """
            package example;
            class Container<E> {}
            class Bound {}
            public class Target<T extends Bound> {
                public void combine(Container<Bound> list, T value, Container<Bound>[] lists, int[][] matrix, Bound... names) {}
            }
        """.trimIndent()) as PsiJavaFile

        assertEquals(
            "<jdoc:///example.Target#combine(example.Container,T,example.Container[],int[][],example.Bound...)>",
            links(file.classes.last().methods.single())
        )
    }

    fun testGenericParameter() {
        val file = myFixture.addFileToProject(
            "example/Target.java", """
            package example;
            public class SampleClass<CS extends CharSequence> {            
                public void takeGenericArgument(CS genericArgument) {}
            }
        """.trimIndent()
        ) as PsiJavaFile

        assertEquals(
            "<jdoc:///example.SampleClass#takeGenericArgument(CS)>",
            links(file.classes.last().methods.single())
        )
    }

    fun testMultipleSelectionsAndJavaFileClasses() {
        val file = myFixture.addFileToProject("example/First.java", """
            package example;
            class First { int field; void method() {} }
            class Second {}
        """.trimIndent()) as PsiJavaFile
        val first = file.classes[0]
        val second = file.classes[1]

        assertEquals("<jdoc:///example.First>\n<jdoc:///example.Second>", links(file))
        assertEquals(
            "<jdoc:///example.Second>\n<jdoc:///example.First#field>\n<jdoc:///example.First#method()>",
            links(second, first.fields.single(), first.methods.single())
        )
        assertEquals("<jdoc:///example.First#method()>", links(first.methods.single().body!!))
        assertNull(links())
    }
}
