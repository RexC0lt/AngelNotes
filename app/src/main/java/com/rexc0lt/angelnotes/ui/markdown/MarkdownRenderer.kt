package com.rexc0lt.angelnotes.ui.markdown

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rexc0lt.angelnotes.data.ImageStore
import com.rexc0lt.angelnotes.ui.components.EvaLabel
import com.rexc0lt.angelnotes.ui.theme.EvaBlack
import com.rexc0lt.angelnotes.ui.theme.EvaGreen
import com.rexc0lt.angelnotes.ui.theme.EvaLine
import com.rexc0lt.angelnotes.ui.theme.EvaMuted
import com.rexc0lt.angelnotes.ui.theme.EvaOrange
import com.rexc0lt.angelnotes.ui.theme.EvaPanel
import com.rexc0lt.angelnotes.ui.theme.EvaText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MarkdownRenderer(
    source: String,
    imageStore: ImageStore,
    modifier: Modifier = Modifier,
    textColor: Color = EvaText,
    maxBlocks: Int? = null,
) {
    val blocks = remember(source) { MarkdownParser.parse(source) }
    val visibleBlocks = maxBlocks?.let { blocks.take(it) } ?: blocks
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        visibleBlocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Header -> MarkdownHeader(block, textColor)
                is MarkdownBlock.Paragraph -> Text(
                    text = renderInlineMarkdown(block.text),
                    color = textColor,
                    style = MaterialTheme.typography.bodyMedium,
                )
                is MarkdownBlock.Quote -> MarkdownQuote(block, textColor)
                is MarkdownBlock.CodeBlock -> MarkdownCode(block.code)
                is MarkdownBlock.Checklist -> MarkdownChecklist(block, textColor)
                is MarkdownBlock.BulletList -> MarkdownBullets(block.items, textColor)
                is MarkdownBlock.NumberedList -> MarkdownNumbered(block.items, textColor)
                is MarkdownBlock.Image -> MarkdownImage(block, imageStore)
            }
        }
        if (maxBlocks != null && blocks.size > maxBlocks) {
            EvaLabel(text = "+ ${blocks.size - maxBlocks} MORE BLOCKS // 開く")
        }
    }
}

@Composable
private fun MarkdownHeader(block: MarkdownBlock.Header, textColor: Color) {
    val style = when (block.level) {
        1 -> MaterialTheme.typography.headlineMedium
        2 -> MaterialTheme.typography.titleLarge
        else -> MaterialTheme.typography.titleMedium
    }
    Text(
        text = renderInlineMarkdown(block.text),
        color = if (block.level <= 2) EvaGreen else textColor,
        style = style,
    )
}

@Composable
private fun MarkdownQuote(block: MarkdownBlock.Quote, textColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(EvaGreen),
        )
        Text(
            text = renderInlineMarkdown(block.text),
            color = textColor,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
        )
    }
}

@Composable
private fun MarkdownCode(code: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .background(EvaBlack, RoundedCornerShape(3.dp))
            .border(1.dp, EvaLine, RoundedCornerShape(3.dp))
            .padding(12.dp),
    ) {
        Text(
            text = code,
            color = EvaGreen,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun MarkdownChecklist(block: MarkdownBlock.Checklist, textColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        block.items.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = item.checked,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = EvaGreen,
                        uncheckedColor = EvaMuted,
                        checkmarkColor = EvaBlack,
                    ),
                )
                Text(
                    text = renderInlineMarkdown(item.text),
                    color = textColor,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun MarkdownBullets(items: List<String>, textColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        items.forEach { item ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("•", color = EvaGreen, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = renderInlineMarkdown(item),
                    color = textColor,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun MarkdownNumbered(items: List<String>, textColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        items.forEachIndexed { index, item ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(
                    text = "${index + 1}.",
                    color = EvaGreen,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = renderInlineMarkdown(item),
                    color = textColor,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun MarkdownImage(block: MarkdownBlock.Image, imageStore: ImageStore) {
    var bitmap by remember(block.path) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(block.path) { mutableStateOf(false) }
    LaunchedEffect(block.path) {
        val file = imageStore.resolve(block.path)
        if (file == null || !file.isFile) {
            failed = true
        } else {
            val decoded = withContext(Dispatchers.IO) {
                BitmapFactory.decodeFile(file.absolutePath)
            }
            if (decoded == null) failed = true else bitmap = decoded
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val currentBitmap = bitmap
        when {
            currentBitmap != null -> Image(
                bitmap = currentBitmap.asImageBitmap(),
                contentDescription = block.alt.ifBlank { "Embedded note image" },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .border(1.dp, EvaLine, RoundedCornerShape(3.dp)),
                contentScale = ContentScale.Fit,
            )
            failed -> Box(
                Modifier
                    .fillMaxWidth()
                    .background(EvaPanel, RoundedCornerShape(3.dp))
                    .border(1.dp, EvaOrange, RoundedCornerShape(3.dp))
                    .padding(16.dp),
            ) {
                EvaLabel(text = "IMAGE UNAVAILABLE // 画像なし", color = EvaOrange)
            }
            else -> LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = EvaGreen,
                trackColor = EvaPanel,
            )
        }
        if (block.alt.isNotBlank()) EvaLabel(text = block.alt)
    }
}

private val inlineMarkdownRegex = Regex(
    "\\*\\*[^*]+\\*\\*|__[^_]+__|~~[^~]+~~|`[^`]+`|\\*[^*\\n]+\\*|_[^_\\n]+_|\\[[^]]+]\\([^)]+\\)",
)

private fun renderInlineMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    inlineMarkdownRegex.findAll(text).forEach { match ->
        append(text.substring(cursor, match.range.first))
        val token = match.value
        when {
            token.startsWith("**") || token.startsWith("__") -> withStyle(
                SpanStyle(fontWeight = FontWeight.Bold, color = EvaGreen),
            ) {
                append(token.substring(2, token.length - 2))
            }
            token.startsWith("~~") -> withStyle(
                SpanStyle(textDecoration = TextDecoration.LineThrough, color = EvaMuted),
            ) {
                append(token.substring(2, token.length - 2))
            }
            token.startsWith("`") -> withStyle(
                SpanStyle(
                    fontFamily = FontFamily.Monospace,
                    color = EvaGreen,
                    background = EvaPanel,
                ),
            ) {
                append(token.substring(1, token.length - 1))
            }
            token.startsWith("*") || token.startsWith("_") -> withStyle(
                SpanStyle(fontStyle = FontStyle.Italic),
            ) {
                append(token.substring(1, token.length - 1))
            }
            token.startsWith("[") -> {
                val link = Regex("^\\[([^]]+)]\\(([^)]+)\\)$").matchEntire(token)
                if (link != null) {
                    withStyle(
                        SpanStyle(color = EvaGreen, textDecoration = TextDecoration.Underline),
                    ) {
                        append(link.groupValues[1])
                    }
                } else {
                    append(token)
                }
            }
            else -> append(token)
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) append(text.substring(cursor))
}
