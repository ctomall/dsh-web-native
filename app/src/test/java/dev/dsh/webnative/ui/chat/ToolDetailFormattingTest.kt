package dev.dsh.webnative.ui.chat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolDetailFormattingTest {
    @Test
    fun toolTypeLabelsAndDiffHighlightingWork() {
        assertEquals("读取", toolTypeLabel("read"))
        assertEquals("读取", toolTypeLabel("read_file"))
        assertEquals("图片", toolTypeLabel("read_image"))
        assertEquals("终端", toolTypeLabel("bash"))
        assertEquals("终端", toolTypeLabel("run_command"))
        assertEquals("搜索", toolTypeLabel("grep"))
        assertEquals("搜索", toolTypeLabel("web_search"))
        assertEquals("编辑", toolTypeLabel("edit_file"))
        assertEquals("编辑", toolTypeLabel("apply_patch"))
        assertEquals("编辑", toolTypeLabel("write_file"))
        assertNull(toolTypeLabel("mystery_tool"))

        assertFalse(looksLikeDiff("plain output\nsecond line"))
        assertFalse(looksLikeDiff("+++ only header\n--- only header"))
        assertTrue(looksLikeDiff("@@ -1 +1 @@\n-old\n+new"))
        assertTrue(looksLikeDiff("just a line\n-added line"))
        val styled = diffHighlighted("@@ -1 +1 @@\n-old\n+new")
        assertEquals(3, styled.spanStyles.size)
    }

    @Test
    fun prettyToolArgumentsFormatsJsonOrKeepsRaw() {
        assertEquals("{\n  \"a\": 1\n}", prettyToolArguments("{\"a\":1}"))
        assertEquals("not json", prettyToolArguments("not json"))
        assertEquals("", prettyToolArguments(""))
    }

    @Test
    fun toolDetailsAsTextJoinsPrettyArgumentsAndResults() {
        val details = listOf(
            ToolCallDetail("c1", "glob", "{\"pattern\":\"*.kt\"}", "Main.kt"),
            ToolCallDetail("c2", "read", "not json", null, isError = true),
        )
        val text = toolDetailsAsText(details)
        assertEquals(
            "glob\n参数：\n{\n  \"pattern\": \"*.kt\"\n}\n结果：\nMain.kt\n\nread（失败）\n参数：\nnot json",
            text,
        )
    }
}
