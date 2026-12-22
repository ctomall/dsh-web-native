package dev.dsh.webnative.ui.automation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class AutomationRecommendationRuleTest {
    private val shanghai = ZoneId.of("Asia/Shanghai")
    private val tuesdayMorning = ZonedDateTime.of(2026, 12, 22, 8, 0, 0, 0, shanghai)

    @Test
    fun workdaysUseNextLocalOccurrenceConvertedToUtc() {
        assertEquals(
            "DTSTART:20261222T010000Z\nRRULE:FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR",
            automationRecommendationRrule("工作日 9:00", tuesdayMorning),
        )
    }

    @Test
    fun dailyRollsPastTimeToTomorrowAndWeeklyFindsNextWeekday() {
        val atTen = tuesdayMorning.withHour(10)
        assertEquals(
            "DTSTART:20261223T010000Z\nRRULE:FREQ=DAILY",
            automationRecommendationRrule("每天 9:00", atTen),
        )
        assertEquals(
            "DTSTART:20261225T080000Z\nRRULE:FREQ=WEEKLY;BYDAY=FR",
            automationRecommendationRrule("周五 16:00", atTen),
        )
        assertEquals(
            "DTSTART:20261227T120000Z\nRRULE:FREQ=WEEKLY;BYDAY=SU",
            automationRecommendationRrule("周日 20:00", atTen),
        )
    }

    @Test
    fun rejectsUnknownTextOrImpossibleTimes() {
        assertNull(automationRecommendationRrule("偶尔 9:00", tuesdayMorning))
        assertNull(automationRecommendationRrule("每天 24:00", tuesdayMorning))
    }
}
