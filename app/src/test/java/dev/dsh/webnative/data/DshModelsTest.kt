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
}
