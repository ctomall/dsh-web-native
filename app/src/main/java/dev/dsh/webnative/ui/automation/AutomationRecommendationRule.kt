package dev.dsh.webnative.ui.automation

import java.time.DayOfWeek
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Turn a recommendation's displayed schedule (for example "工作日 9:00" or
 * "周五 16:00") into the two-line RRULE form the automation create dialog
 * accepts. The first occurrence is the next matching local wall-clock time,
 * then expressed in UTC for DTSTART so the RRULE needs no TZID parameter.
 */
internal fun automationRecommendationRrule(
    schedule: String,
    now: ZonedDateTime = ZonedDateTime.now(),
): String? {
    val match = Regex("^(每天|工作日|周([一二三四五六日天]))\\s+(\\d{1,2}):(\\d{2})$").matchEntire(schedule.trim())
        ?: return null
    val hour = match.groupValues[3].toIntOrNull()?.takeIf { it in 0..23 } ?: return null
    val minute = match.groupValues[4].toIntOrNull()?.takeIf { it in 0..59 } ?: return null
    val days: Set<DayOfWeek> = when (val day = match.groupValues[1]) {
        "每天" -> DayOfWeek.entries.toSet()
        "工作日" -> setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
        else -> setOf(
            when (day.removePrefix("周")) {
                "一" -> DayOfWeek.MONDAY
                "二" -> DayOfWeek.TUESDAY
                "三" -> DayOfWeek.WEDNESDAY
                "四" -> DayOfWeek.THURSDAY
                "五" -> DayOfWeek.FRIDAY
                "六" -> DayOfWeek.SATURDAY
                else -> DayOfWeek.SUNDAY
            },
        )
    }
    var start = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
    if (!start.isAfter(now)) start = start.plusDays(1)
    while (start.dayOfWeek !in days) start = start.plusDays(1)
    val code = listOf(
        DayOfWeek.MONDAY to "MO", DayOfWeek.TUESDAY to "TU", DayOfWeek.WEDNESDAY to "WE",
        DayOfWeek.THURSDAY to "TH", DayOfWeek.FRIDAY to "FR", DayOfWeek.SATURDAY to "SA", DayOfWeek.SUNDAY to "SU",
    ).filter { it.first in days }.joinToString(",") { it.second }
    val freq = if (days.size == 7) "FREQ=DAILY" else "FREQ=WEEKLY;BYDAY=$code"
    val stamp = start.withZoneSameInstant(ZoneOffset.UTC)
        .format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.ROOT))
    return "DTSTART:$stamp\nRRULE:$freq"
}
