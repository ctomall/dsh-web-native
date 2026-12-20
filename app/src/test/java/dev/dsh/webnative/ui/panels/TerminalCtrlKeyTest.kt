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
}
