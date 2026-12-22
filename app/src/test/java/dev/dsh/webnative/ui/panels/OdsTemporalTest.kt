package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertEquals
import org.junit.Test

class OdsTemporalTest {
    @Test
    fun formatsOdsDurationsIncludingDaysWeeksAndFractionalSeconds() {
        assertEquals("12:34:56", formatOdsTemporalFallback("PT12H34M56S"))
        assertEquals("26:05:09", formatOdsTemporalFallback("PT26H5M9S"))
        assertEquals("49:00:00", formatOdsTemporalFallback("P2DT1H"))
        assertEquals("-00:00:01.50", formatOdsTemporalFallback("-PT0H0M1.50S"))
    }

    @Test
    fun normalizesIsoDateTimeAndLeavesOrdinaryStringsAlone() {
        assertEquals("2024-01-01 12:34:56", formatOdsTemporalFallback("2024-01-01T12:34:56"))
        assertEquals("2024-01-01 12:34:56", formatOdsTemporalFallback("2024-01-01T12:34:56Z"))
        assertEquals("2024-01-01", formatOdsTemporalFallback("2024-01-01"))
        assertEquals("plain PT1H text", formatOdsTemporalFallback("plain PT1H text"))
        assertEquals("hello", formatOdsTemporalFallback("hello"))
    }
}
