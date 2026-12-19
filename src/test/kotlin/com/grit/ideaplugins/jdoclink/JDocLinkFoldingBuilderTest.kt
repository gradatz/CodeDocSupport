package com.grit.ideaplugins.jdoclink

import com.intellij.openapi.util.TextRange
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class JDocLinkFoldingBuilderTest : BasePlatformTestCase() {
    fun testPlaceholdersRangesAndDefaultCollapse() {
        val links = listOf(
            "<jdoc://group/parent/artifact/example.Target>",
            "<jdoc://group/parent/artifact/example.Target#FIELD>",
            "<jdoc://group/parent/artifact/example.Target#method(java.lang.String,int[])>"
        )
        val text = "Before ${links.joinToString(" and ")} after"
        val file = myFixture.configureByText("links.md", text)
        val builder = JDocLinkFoldingBuilder()
        val descriptors = builder.buildFoldRegions(file, myFixture.editor.document, false)

        assertEquals(3, descriptors.size)
        assertEquals(listOf("~Target", "~Target#FIELD", "~Target#method"), descriptors.map { it.placeholderText })
        links.forEachIndexed { index, link ->
            val start = text.indexOf(link)
            assertEquals(TextRange(start + 1, start + link.length - 1), descriptors[index].range)
            assertTrue(builder.isCollapsedByDefault(descriptors[index].element))
        }
    }

    fun testIncompleteLinkIsNotFolded() {
        val file = myFixture.configureByText("links.md", "Before <jdoc://group/parent/artifact/example.Target")
        val descriptors = JDocLinkFoldingBuilder().buildFoldRegions(file, myFixture.editor.document, false)
        assertEmpty(descriptors)
    }
}