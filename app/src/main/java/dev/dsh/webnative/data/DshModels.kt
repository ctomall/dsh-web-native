package dev.dsh.webnative.data

import org.json.JSONObject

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

/** Flattened fields from the real `session/projections` values (stats / goal / pressure). */
data class DshProjectionSummary(
    val title: String?,
    val goalObjective: String?,
    val turns: Int,
    val steps: Int,
    val decodeTokens: Long,
    val decodeMs: Long,
    val uncachedInputTokens: Long,
    val outputTokens: Long,
    val cacheReadTokens: Long,
    val pressureTokens: Long,
    val contextWindow: Long,
    val permission: String?,
    val selectedModelProvider: String? = null,
    val selectedModelId: String? = null,
    val goalId: String? = null,
    val goalRevision: Int = 0,
    val goalPhase: String? = null,
    val goalMaxRounds: Int = 0,
    val goalRoundsStarted: Int = 0,
) {
    val tokensPerSecond: Int
        get() = if (decodeMs > 0) (decodeTokens * 1000 / decodeMs).toInt() else 0

    val totalTokens: Long
        get() = uncachedInputTokens + outputTokens + cacheReadTokens

    val cacheHitPercent: Int
        get() {
            val input = uncachedInputTokens + cacheReadTokens
            return if (input > 0) (cacheReadTokens * 100 / input).toInt() else 0
        }

    val contextPercent: Int
        get() = if (contextWindow > 0) (pressureTokens * 100 / contextWindow).toInt() else 0
}

/** Live `goals/get` view: durable fields plus process-local activation (`armed` / `disarmed`). */
data class DshGoalView(
    val id: String,
    val revision: Int,
    val objective: String,
    val phase: String?,
    val maxGoalRounds: Int,
    val roundsStarted: Int,
    val activation: String?,
)

/** Parse a `goals/get` value; returns null for the `undefined` reply when the session has no goal. */
fun parseGoalView(o: JSONObject): DshGoalView? {
    val id = o.optString("id").takeIf { it.isNotBlank() } ?: return null
    return DshGoalView(
        id = id,
        revision = o.optInt("revision", 0),
        objective = o.optString("objective"),
        phase = o.optString("phase").takeIf { it.isNotBlank() },
        maxGoalRounds = o.optInt("maxGoalRounds", 0),
        roundsStarted = o.optInt("roundsStarted", 0),
        activation = o.optString("activation").takeIf { it.isNotBlank() },
    )
}

sealed interface BackendStatus {
    data object NotConfigured : BackendStatus
    data object Loading : BackendStatus
    data class Ready(val count: Int) : BackendStatus
    data class Failed(val message: String) : BackendStatus
}

data class DshHistoryRecord(
    val seq: Long,
    val time: Long,
    val type: String,
    val data: JSONObject,
)

data class DshHistoryPage(
    val cursor: Long,
    val hasMore: Boolean,
    val records: List<DshHistoryRecord>,
)

/** Durable image reference carried by a tool result's `image` content part. */
data class DshImageAttachment(
    val attachmentId: String,
    val mediaType: String,
    val bytes: Int = 0,
    val width: Int = 0,
    val height: Int = 0,
    val name: String = "",
    val path: String = "",
)
