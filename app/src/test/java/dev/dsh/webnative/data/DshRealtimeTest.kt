package dev.dsh.webnative.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DshRealtimeTest {
    @Test
    fun textDeltaIsAppendedAsVisibleText() {
        assertEquals("hello", assistantStreamTextChunk("text-delta", "hello"))
    }

    @Test
    fun batchedTextChunksAreJoined() {
        assertEquals("你好！", assistantStreamTextChunk("text-chunks", "", listOf("你", "好", "！")))
    }

    @Test
    fun reasoningAndFinishChunksDoNotAddVisibleText() {
        assertEquals("", assistantStreamTextChunk("reasoning-delta", "thinking"))
        assertEquals("", assistantStreamTextChunk("finish", ""))
    }
}
