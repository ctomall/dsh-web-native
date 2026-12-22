package dev.dsh.webnative.ui.panels

private val ODS_DURATION = Regex("^(-)?P(?:(\\d+)D)?T(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+(?:\\.\\d+)?)S)?$")

/** Make ODS attribute-only date/time fallbacks readable without changing strings. */
internal fun formatOdsTemporalFallback(value: String): String {
    val text = value.trim()
    val duration = ODS_DURATION.matchEntire(text)
    if (duration != null) {
        val sign = if (duration.groupValues[1] == "-") "-" else ""
        val days = duration.groupValues[2].toLongOrNull() ?: 0L
        val hours = duration.groupValues[3].toLongOrNull() ?: 0L
        val minutes = duration.groupValues[4].toLongOrNull() ?: 0L
        val seconds = duration.groupValues[5]
        val wholeSeconds = seconds.substringBefore('.').padStart(2, '0').ifEmpty { "00" }
        val fraction = if ('.' in seconds) "." + seconds.substringAfter('.') else ""
        return "%s%02d:%02d:%s%s".format(sign, days * 24 + hours, minutes, wholeSeconds, fraction)
    }
    if (text.length >= 19 && text[4] == '-' && text[7] == '-' && text[10] in "T ") {
        return text.substring(0, 10) + " " + text.substring(11).trimEnd('Z')
    }
    return value
}
