package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TerminalCtrlKeyTest {
    @Test
    fun mapsLettersAndNonLetterControlKeys() {
        assertEquals('\u0001', terminalCtrlCharacter('a'))
        assertEquals('\u001a', terminalCtrlCharacter('Z'))
        assertEquals('\u0000', terminalCtrlCharacter(' '))
        assertEquals('\u0000', terminalCtrlCharacter('@'))
        assertEquals('\u001b', terminalCtrlCharacter('['))
        assertEquals('\u001c', terminalCtrlCharacter('\\'))
        assertEquals('\u001d', terminalCtrlCharacter(']'))
        assertEquals('\u001e', terminalCtrlCharacter('^'))
        assertEquals('\u001f', terminalCtrlCharacter('_'))
        assertEquals('\u007f', terminalCtrlCharacter('?'))
        assertNull(terminalCtrlCharacter('!'))
        assertNull(terminalCtrlCharacter('可'))

        assertEquals("Ctrl+A", terminalCtrlKeyName('a'))
        assertEquals("Ctrl+Space", terminalCtrlKeyName(' '))
        assertEquals("Ctrl+[", terminalCtrlKeyName('['))
        assertEquals("Ctrl+?", terminalCtrlKeyName('?'))
    }

    @Test
    fun navigationEditingAndFunctionKeysUseXtermSequences() {
        assertEquals("\u001b[H", terminalKeySequence("Home"))
        assertEquals("\u001b[F", terminalKeySequence("End"))
        assertEquals("\u001b[5~", terminalKeySequence("PgUp"))
        assertEquals("\u001b[6~", terminalKeySequence("PgDn"))
        assertEquals("\u001b[2~", terminalKeySequence("Ins"))
        assertEquals("\u001b[3~", terminalKeySequence("Del"))
        assertEquals("\u001b[Z", terminalKeySequence("Shift+Tab"))
        assertEquals("\u001b[1;5C", terminalKeySequence("Ctrl+→"))
        assertEquals("\u001b[1;5D", terminalKeySequence("Ctrl+←"))
        assertEquals("\u001bOP", terminalKeySequence("F1"))
        assertEquals("\u001b[24~", terminalKeySequence("F12"))
        assertEquals("\u0000", terminalKeySequence("Ctrl+Space"))
        assertEquals("\u001b[D", terminalKeySequence("←"))
        assertNull(terminalKeySequence("not-a-key"))
        assertEquals(terminalKeySequences.size, terminalKeySequences.map { it.first }.toSet().size)
    }
}
