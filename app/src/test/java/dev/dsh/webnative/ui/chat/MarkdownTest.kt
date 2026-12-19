package dev.dsh.webnative.ui.chat

import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownTest {
    @Test
    fun parsesHeadingsBulletsImagesParagraphsAndCode() {
        val blocks = parseMarkdownBlocks(
            """
            Intro **bold**.

            ### 交付文件
            - [成片 MP4](<C:/tmp/a.mp4>)
            - **终章**

            ![封面](<C:/tmp/c.jpg>)

            ```kotlin
            val x = 1
            ```
            """.trimIndent(),
        )
        assertTrue(blocks[0] is MarkdownBlock.Paragraph)
        assertEquals("### 交付文件".removePrefix("### "), (blocks[1] as MarkdownBlock.Heading).text)
        assertEquals(3, (blocks[1] as MarkdownBlock.Heading).level)
        assertTrue(blocks[2] is MarkdownBlock.Bullet)
        assertTrue(blocks[3] is MarkdownBlock.Bullet)
        assertEquals("封面", (blocks[4] as MarkdownBlock.Image).alt)
        assertEquals("C:/tmp/c.jpg", (blocks[4] as MarkdownBlock.Image).url)
        assertEquals("kotlin", (blocks[5] as MarkdownBlock.Code).language)
        assertEquals("val x = 1", (blocks[5] as MarkdownBlock.Code).text)
    }

    @Test
    fun inlineCodeUsesProvidedFontSize() {
        val code = inlineMarkdown("run `x = 1` now", codeFontSize = 18)
        assertEquals(1, code.spanStyles.count { it.item.fontSize == 18.sp })
        assertEquals(1, inlineMarkdown("run `x = 1` now").spanStyles.count { it.item.fontSize == 13.sp })
    }
}
