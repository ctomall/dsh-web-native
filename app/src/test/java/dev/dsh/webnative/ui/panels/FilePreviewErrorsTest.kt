package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertEquals
import org.junit.Test

class FilePreviewErrorsTest {
    @Test
    fun describesNotFoundAndTransportFailuresConcisely() {
        val notFound = "DSH error: {\"code\":\"workspace-file\\/not-found\",\"message\":\"no entry at \\\"x.txt\\\"\"}"
        assertEquals("文件不存在或已被移动", describeFilePreviewError(notFound))
        assertEquals("无法连接 DSH，请检查连接后重试", describeFilePreviewError("Failed to connect to /127.0.0.1:53999"))
        assertEquals("无法连接 DSH，请检查连接后重试", describeFilePreviewError("request timed out"))
        assertEquals("无法连接 DSH，请检查连接后重试", describeFilePreviewError("Unable to resolve host \"dsh.local\""))
        assertEquals("连接凭证无效或已过期，请重新连接 DSH", describeFilePreviewError("HTTP 401: unauthorized"))
        assertEquals("连接凭证无效或已过期，请重新连接 DSH", describeFilePreviewError("Invalid token"))
        assertEquals("permission denied by host", describeFilePreviewError("permission denied by host"))
    }
}
