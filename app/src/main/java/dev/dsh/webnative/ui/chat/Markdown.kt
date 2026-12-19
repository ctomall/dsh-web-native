package dev.dsh.webnative.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.dsh.webnative.ui.theme.DshColors
import dev.dsh.webnative.ui.theme.DshThemePreference

@Immutable
sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class Bullet(val text: String) : MarkdownBlock
    data class Image(val alt: String, val url: String) : MarkdownBlock
    data class Code(val language: String, val text: String) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
}

/**
 * Small, dependency-free Markdown block parser covering what DSH assistant
 * messages actually contain: ATX headings, paragraphs, `-` bullets, images,
 * fenced code and blockquotes. Inline **bold**, `code` and links are styled
 * by [inlineMarkdown].
 */
fun parseMarkdownBlocks(source: String): List<MarkdownBlock> {
    val lines = source.replace("\r\n", "\n").split('\n')
    val out = mutableListOf<MarkdownBlock>()
    val paragraph = StringBuilder()
    var i = 0
    fun flushParagraph() {
        if (paragraph.isNotBlank()) out += MarkdownBlock.Paragraph(paragraph.toString().trim())
        paragraph.clear()
    }
    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()
        when {
            trimmed.isEmpty() -> {
                flushParagraph()
                i++
            }
            trimmed.startsWith("```") -> {
                flushParagraph()
                val language = trimmed.removePrefix("```").trim()
                val code = StringBuilder()
                i++
                while (i < lines.size && !lines[i].trim().startsWith("```")) {
                    code.appendLine(lines[i])
                    i++
                }
                if (i < lines.size) i++
                out += MarkdownBlock.Code(language, code.toString().trimEnd())
            }
            trimmed.startsWith("### ") -> {
                flushParagraph(); out += MarkdownBlock.Heading(3, trimmed.removePrefix("### ").trim()); i++
            }
            trimmed.startsWith("## ") -> {
                flushParagraph(); out += MarkdownBlock.Heading(2, trimmed.removePrefix("## ").trim()); i++
            }
            trimmed.startsWith("# ") -> {
                flushParagraph(); out += MarkdownBlock.Heading(1, trimmed.removePrefix("# ").trim()); i++
            }
            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                flushParagraph(); out += MarkdownBlock.Bullet(trimmed.drop(2).trim()); i++
            }
            trimmed.startsWith("> ") -> {
                flushParagraph(); out += MarkdownBlock.Quote(trimmed.removePrefix("> ").trim()); i++
            }
            else -> {
                val image = IMAGE_LINE.matchEntire(trimmed)
                if (image != null) {
                    flushParagraph()
                    out += MarkdownBlock.Image(
                        alt = image.groupValues[1],
                        url = image.groupValues[2].trim().removeSurrounding("<", ">"),
                    )
                    i++
                } else {
                    paragraph.appendLine(line)
                    i++
                }
            }
        }
    }
    flushParagraph()
    return out
}

private val IMAGE_LINE = Regex("""!\[([^\]]*)\]\(([^)\n]+)\)""")
private val INLINE_TOKEN = Regex("""\*\*(.+?)\*\*|`([^`\n]+)`|\[([^\]\n]+)\]\(([^)\n]+)\)""")

fun inlineMarkdown(text: String, codeFontSize: Int = 13): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    for (match in INLINE_TOKEN.findAll(text)) {
        if (match.range.first > cursor) append(text.substring(cursor, match.range.first))
        val bold = match.groups[1]
        val code = match.groups[2]
        val linkLabel = match.groups[3]
        when {
            bold != null -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                append(inlineMarkdown(bold.value, codeFontSize))
            }
            code != null -> withStyle(
                SpanStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = codeFontSize.sp,
                    background = DshColors.bgLayer3,
                ),
            ) { append(code.value) }

            linkLabel != null -> {
                val label = linkLabel.value
                val url = match.groupValues[4].trim().removeSurrounding("<", ">")
                val linkStyle = SpanStyle(color = DshColors.accent, textDecoration = TextDecoration.Underline)
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    withLink(LinkAnnotation.Url(url, TextLinkStyles(linkStyle))) { append(label) }
                } else {
                    withStyle(linkStyle) { append(label) }
                }
            }
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) append(text.substring(cursor))
}

@Composable
fun MarkdownContent(text: String, modifier: Modifier = Modifier) {
    val blocks = remember(text) { parseMarkdownBlocks(text) }
    val codeDelta = (DshThemePreference.codeFontSize.coerceIn(8, 24) - 11).coerceAtLeast(-3)
    val inlineCodeSize = 13 + codeDelta
    val blockCodeSize = 12 + codeDelta
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> Text(
                    text = inlineMarkdown(block.text, inlineCodeSize),
                    color = DshColors.labelPrimary,
                    fontSize = when (block.level) { 1 -> 19.sp; 2 -> 17.sp; else -> 16.sp },
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
                is MarkdownBlock.Paragraph -> Text(
                    text = inlineMarkdown(block.text, inlineCodeSize),
                    color = DshColors.labelPrimary,
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
                is MarkdownBlock.Bullet -> Row(Modifier.fillMaxWidth()) {
                    Text(
                        "•",
                        color = DshColors.labelTertiary,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        modifier = Modifier.width(14.dp),
                    )
                    Text(
                        text = inlineMarkdown(block.text, inlineCodeSize),
                        color = DshColors.labelPrimary,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
                is MarkdownBlock.Image -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DshColors.bgLayer1)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = "图片",
                        tint = DshColors.labelTertiary,
                        modifier = Modifier.width(18.dp),
                    )
                    Text(
                        text = block.alt.ifBlank { "图片" },
                        color = DshColors.labelSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                is MarkdownBlock.Code -> Text(
                    text = block.text,
                    color = DshColors.labelSecondary,
                    fontSize = blockCodeSize.sp,
                    lineHeight = (blockCodeSize + 6).sp,
                    fontFamily = FontFamily.Monospace,
                    style = TextStyle(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DshColors.bgLayer1)
                        .padding(10.dp),
                )
                is MarkdownBlock.Quote -> Row(Modifier.fillMaxWidth()) {
                    Text("│", color = DshColors.borderL3, fontSize = 14.sp, lineHeight = 24.sp, modifier = Modifier.width(12.dp))
                    Text(
                        inlineMarkdown(block.text, inlineCodeSize),
                        color = DshColors.labelTertiary,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
