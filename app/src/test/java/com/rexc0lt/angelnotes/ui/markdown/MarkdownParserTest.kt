package com.rexc0lt.angelnotes.ui.markdown

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParserTest {
    @Test
    fun parsesRichTextBlocksAndImages() {
        val blocks = MarkdownParser.parse(
            "# Title\n\n" +
                "- [ ] First\n- [x] Second\n\n" +
                "- Bullet\n\n" +
                "```kotlin\nval answer = 42\n```\n\n" +
                "> Quote\n> continued\n\n" +
                "![Diagram](images/diagram.png)",
        )

        assertEquals(6, blocks.size)
        assertEquals(MarkdownBlock.Header(1, "Title"), blocks[0])
        assertEquals(
            MarkdownBlock.Checklist(
                listOf(ChecklistItem("First", false), ChecklistItem("Second", true)),
            ),
            blocks[1],
        )
        assertEquals(MarkdownBlock.BulletList(listOf("Bullet")), blocks[2])
        assertEquals(MarkdownBlock.CodeBlock("val answer = 42"), blocks[3])
        assertEquals(MarkdownBlock.Quote("Quote continued"), blocks[4])
        assertEquals(MarkdownBlock.Image("Diagram", "images/diagram.png"), blocks[5])
    }

    @Test
    fun separatesNumberedListsFromParagraphs() {
        val blocks = MarkdownParser.parse("1. First\n2. Second\n\nPlain **bold** text")

        assertEquals(MarkdownBlock.NumberedList(listOf("First", "Second")), blocks[0])
        assertEquals(MarkdownBlock.Paragraph("Plain **bold** text"), blocks[1])
    }

    @Test
    fun keepsChecklistItemsOutOfBulletLists() {
        val blocks = MarkdownParser.parse("- Bullet\n- [ ] Task")

        assertEquals(MarkdownBlock.BulletList(listOf("Bullet")), blocks[0])
        assertTrue(blocks[1] is MarkdownBlock.Checklist)
    }

    @Test
    fun acceptsUnclosedCodeFence() {
        val blocks = MarkdownParser.parse("```\nline one\nline two")

        assertEquals(MarkdownBlock.CodeBlock("line one\nline two"), blocks.single())
    }
}
