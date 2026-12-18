package dev.dsh.webnative.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DshModelsTest {
    @Test
    fun displayTitlePrefersRealTitleThenBlankFallback() {
        val base = DshSessionSummary(
            sessionId = "s",
            title = null,
            cwd = null,
            updatedAt = 0,
            running = false,
            blank = false,
            agentPreset = null,
            goalObjective = null,
        )
        assertEquals("用安卓原生复刻 dsh 手机端", base.copy(title = "用安卓原生复刻 dsh 手机端").displayTitle)
        assertEquals("新会话", base.copy(blank = true).displayTitle)
        assertEquals("未命名会话", base.displayTitle)
    }

    @Test
    fun projectionDerivedMetricsMatchWebReadouts() {
        val projection = DshProjectionSummary(
            title = "t",
            goalObjective = "g",
            turns = 2,
            steps = 64,
            decodeTokens = 44431,
            decodeMs = 153617,
            uncachedInputTokens = 118600,
            outputTokens = 44431,
            cacheReadTokens = 7437696,
            pressureTokens = 180838,
            contextWindow = 1048576,
            permission = "danger-full-access",
        )
        assertEquals(289, projection.tokensPerSecond)
        assertEquals(7600727L, projection.totalTokens)
        assertEquals(98, projection.cacheHitPercent)
        assertEquals(17, projection.contextPercent)
    }
}
