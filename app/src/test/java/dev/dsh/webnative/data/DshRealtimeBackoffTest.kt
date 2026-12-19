package dev.dsh.webnative.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DshRealtimeBackoffTest {
    @Test
    fun doublesFromTwoSecondsAndCapsAtThirtySeconds() {
        assertEquals(2000L, realtimeReconnectDelayMs(1))
        assertEquals(4000L, realtimeReconnectDelayMs(2))
        assertEquals(8000L, realtimeReconnectDelayMs(3))
        assertEquals(16000L, realtimeReconnectDelayMs(4))
        assertEquals(30000L, realtimeReconnectDelayMs(5))
        assertEquals(30000L, realtimeReconnectDelayMs(6))
    }

    @Test
    fun normalizesOutOfRangeAttempts() {
        assertEquals(2000L, realtimeReconnectDelayMs(0))
        assertEquals(2000L, realtimeReconnectDelayMs(-3))
        assertEquals(30000L, realtimeReconnectDelayMs(99))
    }
}
