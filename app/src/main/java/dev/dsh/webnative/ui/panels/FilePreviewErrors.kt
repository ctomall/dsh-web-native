package dev.dsh.webnative.ui.panels

/** Turn transport/DSH JSON failures into a short, actionable file-preview message. */
internal fun describeFilePreviewError(message: String): String {
    val lower = message.replace("\\/", "/").lowercase()
    return when {
        lower.contains("workspace-file/not-found") -> "文件不存在或已被移动"
        lower.contains("failed to connect") || lower.contains("connect timed out") ||
            lower.contains("timeout") || lower.contains("timed out") -> "无法连接 DSH，请检查连接后重试"
        lower.contains("workspace-file") && lower.contains("permission") -> "没有读取该文件的权限"
        else -> message
    }
}
