package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpreadsheetRefTest {
    @Test
    fun mapsSingleAndMultiLetterColumnsToZeroBasedIndexes() {
        assertEquals(0, xlsxColumnIndex("A1"))
        assertEquals(1, xlsxColumnIndex("B2"))
        assertEquals(25, xlsxColumnIndex("Z9"))
        assertEquals(26, xlsxColumnIndex("AA10"))
        assertEquals(27, xlsxColumnIndex("ab11"))
        assertEquals(702, xlsxColumnIndex("AAA1"))
    }

    @Test
    fun rejectsMissingOrMalformedCellReferences() {
        assertNull(xlsxColumnIndex(null))
        assertNull(xlsxColumnIndex(""))
        assertNull(xlsxColumnIndex("12"))
        assertNull(xlsxColumnIndex("ABCD1"))
    }

    @Test
    fun convertsSharedStringsAndBooleanCellsToDisplayText() {
        val shared = listOf("Header", "正文", "")
        assertEquals("正文", xlsxCellDisplay("s", "1", shared))
        assertEquals("", xlsxCellDisplay("s", "99", shared))
        assertEquals("TRUE", xlsxCellDisplay("b", "1", shared))
        assertEquals("FALSE", xlsxCellDisplay("b", "false", shared))
        assertEquals("A1", xlsxCellDisplay("inlineStr", "A1", shared))
        assertEquals("12.5", xlsxCellDisplay(null, "12.5", shared))
        assertEquals("#DIV/0!", xlsxCellDisplay("e", "#DIV/0!", shared))
    }
}
