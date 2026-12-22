package dev.dsh.webnative.ui.panels

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.floor
import kotlin.math.roundToLong

/** Zero-based column index from an XLSX cell reference such as C5 or AB12. */
internal fun xlsxColumnIndex(cellRef: String?): Int? {
    val ref = cellRef?.trim().orEmpty()
    if (ref.isEmpty()) return null
    var value = 0
    var letters = 0
    for (ch in ref) {
        if (ch in 'A'..'Z' || ch in 'a'..'z') {
            value = value * 26 + (ch.uppercaseChar() - 'A' + 1)
            letters++
            if (letters > 3) return null
        } else {
            break
        }
    }
    return if (letters == 0) null else value - 1
}

/** Convert the raw cell payload to the text Excel shows for simple scalar types. */
internal fun xlsxCellDisplay(cellType: String?, raw: String, sharedStrings: List<String>): String =
    when (cellType) {
        "s" -> sharedStrings.getOrNull(raw.toIntOrNull() ?: -1).orEmpty()
        "b" -> when (raw.trim().lowercase()) {
            "1", "true" -> "TRUE"
            "0", "false" -> "FALSE"
            else -> raw
        }
        else -> raw
    }

private val XLSX_BUILTIN_DATE_FORMATS = mapOf(
    14 to "m/d/yy", 15 to "d-mmm-yy", 16 to "d-mmm", 17 to "mmm-yy",
    18 to "h:mm AM/PM", 19 to "h:mm:ss AM/PM", 20 to "h:mm", 21 to "h:mm:ss",
    22 to "m/d/yy h:mm", 45 to "mm:ss", 46 to "[h]:mm:ss", 47 to "mmss.0",
)

private fun xlsxDateFormatLetters(code: String): String {
    val letters = StringBuilder()
    var i = 0
    var quoted = false
    while (i < code.length) {
        val ch = code[i]
        if (ch == '"') {
            quoted = !quoted
            i++
            continue
        }
        if (quoted) {
            i++
            continue
        }
        if (ch == '[') {
            while (i < code.length && code[i] != ']') i++
            i++
            continue
        }
        if (ch == '\\' || ch == '_' || ch == '*') {
            i += 2
            continue
        }
        if (ch in "yYmMdDhHsS") letters.append(ch.lowercaseChar())
        i++
    }
    return letters.toString()
}

/** Return the number-format code when the style index points at a date/time format. */
internal fun xlsxDateFormatCode(
    styleIndex: Int?,
    xfNumFmtIds: List<Int>,
    customFormats: Map<Int, String>,
): String? {
    val index = styleIndex ?: return null
    val numFmtId = xfNumFmtIds.getOrNull(index) ?: return null
    val code = customFormats[numFmtId] ?: XLSX_BUILTIN_DATE_FORMATS[numFmtId] ?: return null
    return code.takeIf { xlsxDateFormatLetters(it).isNotEmpty() }
}

/**
 * Format an Excel 1900-system serial without locale-dependent number formats.
 * Date-only styles yield yyyy-MM-dd, time styles HH:mm[:ss], and mixed styles both.
 */
internal fun xlsxFormatSerialDateTime(serial: Double, formatCode: String?): String? {
    if (serial.isNaN() || serial < 0.0 || serial >= 2_958_466.0) return null
    val letters = xlsxDateFormatLetters(formatCode.orEmpty())
    val hasDate = letters.any { it == 'y' || it == 'd' }
    val hasTime = letters.any { it == 'h' || it == 's' }
    val hasMonth = letters.contains('m')
    if (!hasDate && !hasTime && !hasMonth) return null
    val days = floor(serial).toLong()
    val millis = ((serial - days.toDouble()) * 86_400_000.0).roundToLong()
    val base = if (days >= 60) LocalDate.of(1899, 12, 30) else LocalDate.of(1899, 12, 31)
    val dateTime = base.plusDays(days).atStartOfDay().plusNanos(millis * 1_000_000)
    val date = if (hasDate || (!hasTime && hasMonth)) dateTime.toLocalDate().toString() else null
    val time = if (hasTime) {
        val pattern = if (letters.contains('s')) "HH:mm:ss" else "HH:mm"
        DateTimeFormatter.ofPattern(pattern).format(dateTime)
    } else null
    return when {
        date != null && time != null -> "$date $time"
        date != null -> date
        else -> time
    }
}
