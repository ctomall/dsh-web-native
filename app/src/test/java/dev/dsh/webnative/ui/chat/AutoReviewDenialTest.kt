package dev.dsh.webnative.ui.chat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoReviewDenialTest {
    @Test
    fun normalizesReviewerReasonAndFallsBackForMissingText() {
        assertNull(normalizeAutoReviewReason(null))
        assertNull(normalizeAutoReviewReason(" \n "))
        assertEquals("reviewer reason", normalizeAutoReviewReason("  reviewer\nreason  "))
        assertEquals("line one line two", normalizeAutoReviewReason("line one\r\nline two"))
        assertEquals("工具未执行。原因：Auto review 未授权此次操作", autoReviewDenialOutput(null))
        assertEquals("工具未执行。原因：unsafe write", autoReviewDenialOutput("unsafe\nwrite"))
    }

    @Test
    fun recognizesDenialIdentityAndReplacesGenericErrorOutputInExports() {
        assertTrue(isAutoReviewDenied("AutoReviewDeniedError", "AUTO_REVIEW_DENIED"))
        assertFalse(isAutoReviewDenied("Error", "AUTO_REVIEW_DENIED"))
        assertFalse(isAutoReviewDenied("AutoReviewDeniedError", "OTHER"))
        assertFalse(isAutoReviewDenied(null, null))
        val detail = ToolCallDetail(
            "call-1",
            "bash",
            "{}",
            resultText = "raw host denial",
            isError = true,
            autoReviewDenied = true,
            autoReviewReason = "unsafe\nwrite",
        )
        val exported = toolDetailsAsText(listOf(detail))
        assertTrue(exported.startsWith("bash（Auto review 已拒绝）"))
        assertTrue(exported.contains("结果：\n工具未执行。原因：unsafe write"))
        assertFalse(exported.contains("raw host denial"))

        val ordinary = ToolCallDetail("c2", "read", "not json", "permission denied by host", isError = true)
        assertFalse(ordinary.autoReviewDenied)
        assertTrue(toolDetailsAsText(listOf(ordinary)).contains("read（失败）"))
    }
}
