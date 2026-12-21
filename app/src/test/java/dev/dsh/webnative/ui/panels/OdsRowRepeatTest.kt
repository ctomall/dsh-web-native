package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertEquals
import org.junit.Test

class OdsRowRepeatTest {
    @Test
    fun repeatsRowsUpToThePreviewLimit() {
        assertEquals(3, odsRepeatedRowCount(3, 0))
        assertEquals(2, odsRepeatedRowCount(2, 198))
        assertEquals(1, odsRepeatedRowCount(0, 0))
    }

    @Test
    fun stopsAtThePreviewBudgetsAndHandlesNegativeRemainingBudget() {
        assertEquals(200, odsRepeatedRowCount(Int.MAX_VALUE, 0))
        assertEquals(0, odsRepeatedRowCount(2, 200))
        assertEquals(0, odsRepeatedRowCount(2, 250))
    }
}
