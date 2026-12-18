package dev.dsh.webnative.data

/** One item from the real DSH `session/list` RPC (projected values flattened for the UI). */
data class DshSessionSummary(
    val sessionId: String,
    val title: String?,
    val cwd: String?,
    val updatedAt: Long,
    val running: Boolean,
    val blank: Boolean,
    val agentPreset: String?,
    val goalObjective: String?,
    val uncachedInputTokens: Long = 0,
    val outputTokens: Long = 0,
    val cacheReadTokens: Long = 0,
)

val DshSessionSummary.displayTitle: String
    get() = title?.takeIf { it.isNotBlank() } ?: if (blank) "新会话" else "未命名会话"

sealed interface BackendStatus {
    data object NotConfigured : BackendStatus
    data object Loading : BackendStatus
    data class Ready(val count: Int) : BackendStatus
    data class Failed(val message: String) : BackendStatus
}
