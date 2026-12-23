package dev.dsh.webnative.ui.panels

/** Turn transport/DSH JSON failures into a short, actionable file-preview message. */
internal fun describeFilePreviewError(message: String): String {
    val lower = message.replace("\\/", "/").lowercase()
    return when {
        lower.contains("workspace-file/not-found") -> "文件不存在或已被移动"
        lower.contains("workspace-file") && lower.contains("permission") -> "没有读取该文件的权限"
        lower.contains("unauthorized") || lower.contains("http 401") || lower.contains("invalid token") ->
            "连接凭证无效或已过期，请重新连接 DSH"
        lower.contains("failed to connect") || lower.contains("connect timed out") ||
            lower.contains("timeout") || lower.contains("timed out") ||
            lower.contains("unable to resolve host") || lower.contains("connection refused") ||
            lower.contains("network is unreachable") -> "无法连接 DSH，请检查连接后重试"
        else -> message
    }
}
