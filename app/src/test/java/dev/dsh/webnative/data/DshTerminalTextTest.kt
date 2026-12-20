package dev.dsh.webnative.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DshTerminalTextTest {
    @Test
    fun stripsColorCsiAndNormalizesCrLf() {
        val raw = "\u001B[31mred\u001B[0m\r\nnext"
        assertEquals("red\nnext", terminalPlainText(raw))
    }

    @Test
    fun stripsOscTitleAndCarriageReturnProgress() {
        val raw = "\u001B]0;cmd title\u001B\\hello\rworld"
        assertEquals("hello\nworld", terminalPlainText(raw))
    }

    @Test
    fun stripsCursorQueriesAndBell() {
        val raw = "C:\\workspace>\u001B[6n\u0007"
        assertEquals("C:\\workspace>", terminalPlainText(raw))
    }

    @Test
    fun backspaceRemovesPreviousVisibleCharacterWithoutCrossingLine() {
        assertEquals("OK", terminalPlainText("OX\bK"))
        assertEquals("A\nB", terminalPlainText("A\n\bB"))
        assertEquals("", terminalPlainText("A\b\b"))
    }
}
