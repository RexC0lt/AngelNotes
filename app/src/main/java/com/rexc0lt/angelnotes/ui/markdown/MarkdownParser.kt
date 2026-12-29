package com.rexc0lt.angelnotes.ui.markdown

sealed interface MarkdownBlock {
    data class Header(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
    data class CodeBlock(val code: String) : MarkdownBlock
    data class Checklist(val items: List<ChecklistItem>) : MarkdownBlock
    data class BulletList(val items: List<String>) : MarkdownBlock
    data class NumberedList(val items: List<String>) : MarkdownBlock
    data class Image(val alt: String, val path: String) : MarkdownBlock
}

data class ChecklistItem(val text: String, val checked: Boolean)

object MarkdownParser {
    private val imageRegex = Regex("^!\\[([^]]*)]\\(([^)]+)\\)$")
    private val headerRegex = Regex("^(#{1,6})\\s+(.+)$")
    private val quoteRegex = Regex("^>\\s?(.*)$")
    private val checklistRegex = Regex("^\\s*[-*+]\\s+\\[([ xX])]\\s+(.+)$")
    private val bulletRegex = Regex("^\\s*[-*+]\\s+(.+)$")
    private val numberedRegex = Regex("^\\s*\\d+[.)]\\s+(.+)$")

    fun parse(source: String): List<MarkdownBlock> {
        val lines = source.replace("\r\n", "\n").replace('\r', '\n').split('\n')
        val blocks = mutableListOf<MarkdownBlock>()
        var index = 0
        while (index < lines.size) {
            val line = lines[index]
            val trimmed = line.trim()
            when {
                trimmed.isEmpty() -> index += 1
                trimmed.startsWith("```") -> {
                    index += 1
                    val code = mutableListOf<String>()
                    while (index < lines.size && !lines[index].trim().startsWith("```")) {
                        code += lines[index]
                        index += 1
                    }
                    if (index < lines.size) index += 1
                    blocks += MarkdownBlock.CodeBlock(code.joinToString("\n"))
                }
                imageRegex.matches(trimmed) -> {
                    val match = imageRegex.matchEntire(trimmed)!!
                    blocks += MarkdownBlock.Image(match.groupValues[1], match.groupValues[2])
                    index += 1
                }
                headerRegex.matches(trimmed) -> {
                    val match = headerRegex.matchEntire(trimmed)!!
                    blocks += MarkdownBlock.Header(match.groupValues[1].length, match.groupValues[2])
                    index += 1
                }
                quoteRegex.matches(trimmed) -> {
                    val quote = mutableListOf<String>()
                    while (index < lines.size) {
                        val match = quoteRegex.matchEntire(lines[index].trim()) ?: break
                        quote += match.groupValues[1]
                        index += 1
                    }
                    blocks += MarkdownBlock.Quote(quote.joinToString(" "))
                }
                checklistRegex.matches(trimmed) -> {
                    val items = mutableListOf<ChecklistItem>()
                    while (index < lines.size) {
                        val match = checklistRegex.matchEntire(lines[index].trim()) ?: break
                        items += ChecklistItem(match.groupValues[2], match.groupValues[1].equals("x", true))
                        index += 1
                    }
                    blocks += MarkdownBlock.Checklist(items)
                }
                bulletRegex.matches(trimmed) -> {
                    val items = mutableListOf<String>()
                    while (index < lines.size) {
                        val trimmedLine = lines[index].trim()
                        if (checklistRegex.matches(trimmedLine)) break
                        val match = bulletRegex.matchEntire(trimmedLine) ?: break
                        items += match.groupValues[1]
                        index += 1
                    }
                    blocks += MarkdownBlock.BulletList(items)
                }
                numberedRegex.matches(trimmed) -> {
                    val items = mutableListOf<String>()
                    while (index < lines.size) {
                        val match = numberedRegex.matchEntire(lines[index].trim()) ?: break
                        items += match.groupValues[1]
                        index += 1
                    }
                    blocks += MarkdownBlock.NumberedList(items)
                }
                else -> {
                    val paragraph = mutableListOf<String>()
                    while (index < lines.size && lines[index].isNotBlank() && !isBlockStart(lines[index])) {
                        paragraph += lines[index].trim()
                        index += 1
                    }
                    if (paragraph.isEmpty()) {
                        paragraph += trimmed
                        index += 1
                    }
                    blocks += MarkdownBlock.Paragraph(paragraph.joinToString(" "))
                }
            }
        }
        return blocks
    }

    private fun isBlockStart(line: String): Boolean {
        val trimmed = line.trim()
        return trimmed.startsWith("```") || imageRegex.matches(trimmed) ||
            headerRegex.matches(trimmed) || quoteRegex.matches(trimmed) ||
            checklistRegex.matches(trimmed) || bulletRegex.matches(trimmed) ||
            numberedRegex.matches(trimmed)
    }
}
