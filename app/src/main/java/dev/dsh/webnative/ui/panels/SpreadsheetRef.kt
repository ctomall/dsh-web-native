package dev.dsh.webnative.ui.panels

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.floor
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** Keep workbook-declared sheet order, appending any unlisted extracted files numerically. */
internal fun xlsxOrderedSheetNumbers(workbookOrder: List<Int>, available: Collection<Int>): List<Int> =
    (workbookOrder.distinct().filter { it in available } + available.filter { it !in workbookOrder }.sorted()).distinct()

/** Text marker that makes omitted blank rows between two present rows visible. */
internal fun xlsxSkippedRowsMarker(previousRow: Int, currentRow: Int): String? {
    val skipped = currentRow - previousRow - 1
    return if (skipped > 0) "…（跳过 $skipped 个空行）…" else null
}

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

private val XLSX_BUILTIN_NUMBER_FORMATS = mapOf(
    0 to "General", 1 to "0", 2 to "0.00", 3 to "#,##0", 4 to "#,##0.00",
    5 to "$#,##0_);($#,##0)", 6 to "$#,##0_);[Red]($#,##0)",
    7 to "$#,##0.00_);($#,##0.00)", 8 to "$#,##0.00_);[Red]($#,##0.00)",
    9 to "0%", 10 to "0.00%", 11 to "0.00E+00", 12 to "# ?/?", 13 to "# ??/??",
    37 to "#,##0_);(#,##0)", 38 to "#,##0_);[Red](#,##0)",
    39 to "#,##0.00_);(#,##0.00)", 40 to "#,##0.00_);[Red](#,##0.00)",
    41 to "#,##0_);(#,##0);\"-\";@", 42 to "$#,##0_);($#,##0);\"-\";@",
    43 to "#,##0.00_);(#,##0.00);\"-\";@", 44 to "$#,##0.00_);($#,##0.00);\"-\";@",
    48 to "##0.0E+0", 49 to "@",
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
internal fun xlsxStyleFormatCode(
    styleIndex: Int?,
    xfNumFmtIds: List<Int>,
    customFormats: Map<Int, String>,
): String? {
    val index = styleIndex ?: return null
    val numFmtId = xfNumFmtIds.getOrNull(index) ?: return null
    return customFormats[numFmtId] ?: XLSX_BUILTIN_DATE_FORMATS[numFmtId]
        ?: XLSX_BUILTIN_NUMBER_FORMATS[numFmtId]
}

internal fun xlsxDateFormatCode(
    styleIndex: Int?,
    xfNumFmtIds: List<Int>,
    customFormats: Map<Int, String>,
): String? {
    val code = xlsxStyleFormatCode(styleIndex, xfNumFmtIds, customFormats) ?: return null
    return code.takeIf {
        xlsxDateFormatLetters(it).isNotEmpty() ||
            Regex("\\[\\s*[hHmMsS]+\\s*]").containsMatchIn(it)
    }
}

/**
 * Format an Excel 1900-system serial without locale-dependent number formats.
 * Date-only styles yield yyyy-MM-dd, time styles HH:mm[:ss], and mixed styles both.
 */
private fun xlsxFormatElapsedSerial(serial: Double, code: String, unit: Char): String {
    val totalSeconds = (serial * 86_400.0).roundToLong()
    val seconds = (totalSeconds % 60).toInt()
    val totalMinutes = totalSeconds / 60
    val totalHours = totalSeconds / 3600
    val hasSeconds = xlsxDateFormatLetters(code).contains('s')
    return when (unit) {
        'h' -> {
            if (hasSeconds) String.format(Locale.US, "%d:%02d:%02d", totalHours, totalMinutes % 60, seconds)
            else String.format(Locale.US, "%d:%02d", totalHours, totalMinutes % 60)
        }
        'm' -> {
            if (hasSeconds) String.format(Locale.US, "%d:%02d", totalMinutes, seconds)
            else totalMinutes.toString()
        }
        else -> totalSeconds.toString()
    }
}

private fun StringBuilder.appendXlsxDateLiteral(text: String): StringBuilder {
    append('\'')
    for (ch in text) {
        if (ch == '\'') append("''") else append(ch)
    }
    return append('\'')
}

private fun xlsxTimeMarkerIndex(code: String): Int {
    var quoted = false
    var i = 0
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
        if (ch == '\\') {
            i += 2
            continue
        }
        if (ch == '[') {
            while (i < code.length && code[i] != ']') i++
            i++
            continue
        }
        if (ch == 'h' || ch == 'H' || ch == 's' || ch == 'S') return i
        if ((ch == 'A' || ch == 'a') && code.regionMatches(i, "AM/PM", 0, 5, ignoreCase = true)) return i
        i++
    }
    return code.length
}

private fun xlsxSimpleTimePattern(code: String): String? {
    if ('"' !in code && '\\' !in code) return null
    val cleaned = code.replace(Regex("\\[[^\\]]*\\]"), "").trim()
    if (cleaned.isEmpty()) return null
    val twelveHour = cleaned.contains("AM/PM", ignoreCase = true)
    val out = StringBuilder()
    var hasTime = false
    var i = 0
    while (i < cleaned.length) {
        val ch = cleaned[i]
        if (ch == '"') {
            val literal = StringBuilder()
            var end = i + 1
            while (end < cleaned.length && cleaned[end] != '"') {
                literal.append(cleaned[end])
                end++
            }
            if (end >= cleaned.length) return null
            out.appendXlsxDateLiteral(literal.toString())
            i = end + 1
        } else if (ch == '\\') {
            if (i + 1 >= cleaned.length) return null
            out.appendXlsxDateLiteral(cleaned[i + 1].toString())
            i += 2
        } else if (ch == '_' || ch == '*') {
            if (i + 1 >= cleaned.length) return null
            i += 2
        } else if (ch == 'h' || ch == 'H') {
            var end = i + 1
            while (end < cleaned.length && (cleaned[end] == 'h' || cleaned[end] == 'H')) end++
            val hourLetter = if (twelveHour) 'h' else 'H'
            repeat((end - i).coerceAtMost(2)) { out.append(hourLetter) }
            hasTime = true
            i = end
        } else if (ch == 'm' || ch == 'M') {
            var end = i + 1
            while (end < cleaned.length && (cleaned[end] == 'm' || cleaned[end] == 'M')) end++
            repeat((end - i).coerceAtMost(2)) { out.append('m') }
            hasTime = true
            i = end
        } else if (ch == 's' || ch == 'S') {
            var end = i + 1
            while (end < cleaned.length && (cleaned[end] == 's' || cleaned[end] == 'S')) end++
            repeat((end - i).coerceAtMost(2)) { out.append('s') }
            hasTime = true
            i = end
        } else if ((ch == 'A' || ch == 'a') && cleaned.regionMatches(i, "AM/PM", 0, 5, ignoreCase = true)) {
            out.append('a')
            i += 5
        } else if (ch in ":.,/- ") {
            out.append(ch)
            i++
        } else {
            return null
        }
    }
    return out.toString().takeIf { hasTime }
}

private fun xlsxSimpleDatePattern(code: String): String? {
    val cleaned = code.replace(Regex("\\[[^\\]]*\\]"), "").trim()
    if (cleaned.isEmpty()) return null
    val out = StringBuilder()
    var hasDateToken = false
    var i = 0
    while (i < cleaned.length) {
        val ch = cleaned[i]
        if (ch == '\\' || ch == '_' || ch == '*') {
            if (i + 1 >= cleaned.length) return null
            if (ch == '\\') out.appendXlsxDateLiteral(cleaned[i + 1].toString())
            i += 2
        } else if (ch == '"') {
            val literal = StringBuilder()
            var end = i + 1
            while (end < cleaned.length && cleaned[end] != '"') {
                literal.append(cleaned[end])
                end++
            }
            if (end >= cleaned.length) return null
            out.appendXlsxDateLiteral(literal.toString())
            i = end + 1
        } else if (ch == 'd' || ch == 'D') {
            var end = i + 1
            while (end < cleaned.length && (cleaned[end] == 'd' || cleaned[end] == 'D')) end++
            when (end - i) {
                1 -> out.append('d')
                2 -> out.append("dd")
                3 -> out.append("EEE")
                else -> out.append("EEEE")
            }
            hasDateToken = true
            i = end
        } else {
            when {
                ch == 'y' || ch == 'Y' -> {
                    out.append('y')
                    hasDateToken = true
                }
                ch == 'm' || ch == 'M' -> {
                    out.append('M')
                    hasDateToken = true
                }
                ch in "/.-, " -> out.append(ch)
                else -> return null
            }
            i++
        }
    }
    return out.toString().takeIf { hasDateToken }
}

internal fun xlsxFormatSerialDateTime(serial: Double, formatCode: String?, date1904: Boolean = false): String? {
    if (serial.isNaN() || serial < 0.0 || serial >= 2_958_466.0) return null
    val code = formatCode.orEmpty()
    val elapsed = Regex("\\[\\s*([hHmMsS]+)\\s*]").find(code)
    if (elapsed != null) {
        return xlsxFormatElapsedSerial(serial, code, elapsed.groupValues[1].lowercase()[0])
    }
    val letters = xlsxDateFormatLetters(code)
    val hasDate = letters.any { it == 'y' || it == 'd' }
    val hasTime = letters.any { it == 'h' || it == 's' }
    val hasMonth = letters.contains('m')
    if (!hasDate && !hasTime && !hasMonth) return null
    val adjusted = if (date1904) serial + 1_462.0 else serial
    val days = floor(adjusted).toLong()
    val millis = ((adjusted - days.toDouble()) * 86_400_000.0).roundToLong()
    val base = if (days >= 60) LocalDate.of(1899, 12, 30) else LocalDate.of(1899, 12, 31)
    val dateTime = base.plusDays(days).atStartOfDay().plusNanos(millis * 1_000_000)
    val timeMarker = if (hasTime) xlsxTimeMarkerIndex(code) else code.length
    val datePartCode = if (hasTime) code.substring(0, timeMarker).trim() else code.trim()
    val monthNamePattern = xlsxSimpleDatePattern(datePartCode)
    val date = if (hasDate || (!hasTime && hasMonth)) {
        if (monthNamePattern != null) DateTimeFormatter.ofPattern(monthNamePattern, Locale.ENGLISH).format(dateTime)
        else dateTime.toLocalDate().toString()
    } else null
    val time = if (hasTime) {
        val hasSeconds = letters.contains('s')
        val twelveHour = code.contains("AM/PM", ignoreCase = true)
        val timeCode = if (hasDate) code.substring(timeMarker) else code
        val literalTimePattern = xlsxSimpleTimePattern(timeCode)
        val pattern = literalTimePattern ?: when {
            twelveHour -> (if (code.contains("hh", ignoreCase = true)) "hh" else "h") +
                (if (hasSeconds) ":mm:ss a" else ":mm a")
            hasSeconds -> "HH:mm:ss"
            else -> "HH:mm"
        }
        DateTimeFormatter.ofPattern(pattern, Locale.US).format(dateTime)
    } else null
    return when {
        date != null && time != null -> "$date $time"
        date != null -> date
        else -> time
    }
}

private fun xlsxCleanNumberPattern(section: String): String {
    val out = StringBuilder()
    var i = 0
    var quoted = false
    while (i < section.length) {
        val ch = section[i]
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
            while (i < section.length && section[i] != ']') i++
            i++
            continue
        }
        if (ch == '\\' || ch == '_' || ch == '*') {
            i += 2
            continue
        }
        out.append(ch)
        i++
    }
    return out.toString()
}

/** ODS cells usually carry text:p; when they do not, show a percentage value the way a spreadsheet UI would. */
internal fun formatOdsPercentageFallback(value: String): String {
    val number = value.toDoubleOrNull() ?: return value
    if (!number.isFinite()) return value
    val pct = BigDecimal.valueOf(number).multiply(BigDecimal(100))
        .setScale(6, RoundingMode.HALF_UP).stripTrailingZeros()
    return if (pct.scale() < 0) "${pct.setScale(0).toPlainString()}%" else "${pct.toPlainString()}%"
}

private const val XLSX_CURRENCY_CHARS = "$€£¥￥₹₽₩₫₱₴₦฿₺₸₵₿₪₡₲"

private fun xlsxCurrencySymbol(section: String): String? {
    var i = 0
    var quoted = false
    while (i < section.length) {
        val ch = section[i]
        if (ch == '"') {
            quoted = !quoted
            i++
            continue
        }
        if (quoted) {
            i++
            continue
        }
        if (ch == '\\' || ch == '_' || ch == '*') {
            i += 2
            continue
        }
        if (ch == '[') {
            if (i + 1 < section.length && section[i + 1] == '$') {
                var j = i + 2
                while (j < section.length && section[j] == ' ') j++
                val start = j
                while (j < section.length && section[j] != '-' && section[j] != ']') j++
                val bracketedSymbol = section.substring(start, j)
                if (bracketedSymbol.isNotEmpty()) return bracketedSymbol
            }
            while (i < section.length && section[i] != ']') i++
            i++
            continue
        }
        if (ch in XLSX_CURRENCY_CHARS) return ch.toString()
        i++
    }
    return null
}

/**
 * Apply simple positive-number spreadsheet formats: percent, thousands/decimal
 * grouping and common currency symbols. Unsupported/exotic formats keep raw.
 */
private fun xlsxSplitFormatSections(code: String): List<String> {
    val sections = mutableListOf<String>()
    val current = StringBuilder()
    var depth = 0
    var quoted = false
    for (ch in code) {
        if (ch == '"') quoted = !quoted
        if (!quoted) {
            if (ch == '[') depth++
            if (ch == ']' && depth > 0) depth--
            if (ch == ';' && depth == 0) {
                sections.add(current.toString())
                current.setLength(0)
                continue
            }
        }
        current.append(ch)
    }
    sections.add(current.toString())
    return sections
}

private fun xlsxApproxFraction(value: BigDecimal, pattern: String): String? {
    val slash = pattern.indexOf('/')
    if (slash < 0) return null
    val denominatorDigits = pattern.substring(slash + 1).count { it == '?' }
    if (denominatorDigits !in 1..3) return null
    var maxDenominator = 1
    repeat(denominatorDigits) { maxDenominator *= 10 }
    maxDenominator -= 1
    val number = value.toDouble()
    val whole = floor(number).toInt()
    val fraction = number - whole
    if (fraction < 1e-10) return whole.toString()
    var bestNumerator = 0
    var bestDenominator = 1
    var bestError = Double.MAX_VALUE
    for (denominator in 1..maxDenominator) {
        val numerator = (fraction * denominator).roundToInt()
        if (numerator <= 0) continue
        val error = abs(fraction - numerator.toDouble() / denominator)
        if (error < bestError - 1e-12) {
            bestError = error
            bestNumerator = numerator
            bestDenominator = denominator
        }
    }
    if (bestNumerator >= bestDenominator) return (whole + 1).toString()
    val hasWholePlaceholder = pattern.substringBefore('?').any { it == '0' || it == '#' }
    return when {
        whole > 0 && hasWholePlaceholder -> "$whole $bestNumerator/$bestDenominator"
        whole > 0 -> "${whole * bestDenominator + bestNumerator}/$bestDenominator"
        else -> "$bestNumerator/$bestDenominator"
    }
}

private fun xlsxQuotedNumberLiterals(section: String): Pair<String, String> {
    val prefix = StringBuilder()
    val suffix = StringBuilder()
    var seenPlaceholder = false
    var i = 0
    while (i < section.length) {
        val ch = section[i]
        when {
            ch == '"' -> {
                val text = StringBuilder()
                var j = i + 1
                while (j < section.length) {
                    if (section[j] == '"') {
                        if (j + 1 < section.length && section[j + 1] == '"') {
                            text.append('"')
                            j += 2
                            continue
                        }
                        j++
                        break
                    }
                    text.append(section[j])
                    j++
                }
                val literal = text.toString()
                if (literal.isNotEmpty()) {
                    if (seenPlaceholder) suffix.append(literal) else prefix.append(literal)
                }
                i = j
            }
            ch == '[' -> {
                while (i < section.length && section[i] != ']') i++
                i++
            }
            ch == '\\' -> {
                val literal = if (i + 1 < section.length) section[i + 1].toString() else ""
                if (literal.isNotEmpty()) {
                    if (seenPlaceholder) suffix.append(literal) else prefix.append(literal)
                }
                i += 2
            }
            ch == '_' || ch == '*' -> i += 2
            else -> {
                if (ch == '0' || ch == '#' || ch == '?') seenPlaceholder = true
                i++
            }
        }
    }
    return prefix.toString() to suffix.toString()
}

private fun xlsxFormatNumberSection(value: BigDecimal, section: String, automaticMinus: Boolean): String? {
    val pattern = xlsxCleanNumberPattern(section).trim()
    val fraction = '/' in pattern && '?' in pattern
    if (pattern.isEmpty() || '@' in pattern || ('?' in pattern && !fraction)) return null
    val scientific = pattern.contains('E') || pattern.contains('e')
    val percent = '%' in pattern
    val symbol = xlsxCurrencySymbol(section)
    if (!percent && symbol == null && pattern.none { it == '0' || it == '#' || it == '?' }) return null
    val dot = pattern.indexOf('.')
    var decimals = 0
    if (dot >= 0) {
        var i = dot + 1
        while (i < pattern.length && pattern[i] in "0#") {
            decimals++
            i++
        }
    }
    val grouping = pattern.substringBefore('.').contains(',')
    val scaled = if (percent) value.movePointRight(2) else value
    val numberPattern = if (scientific) {
        pattern.replace('e', 'E').replace("E+", "E")
    } else {
        (if (grouping) "#,##0" else "0") +
            if (decimals > 0) "." + "0".repeat(decimals) else ""
    }
    val formatter = try {
        DecimalFormat(numberPattern, DecimalFormatSymbols(Locale.US))
    } catch (_: IllegalArgumentException) {
        return null
    }
    formatter.roundingMode = RoundingMode.HALF_UP
    val number = if (fraction) {
        xlsxApproxFraction(scaled.abs(), pattern) ?: return null
    } else {
        formatter.format(scaled.abs()).let { text ->
            if (scientific && pattern.contains("E+", ignoreCase = true)) {
                Regex("E(\\d)").replace(text) { match -> "E+" + match.groupValues[1] }
            } else {
                text
            }
        }
    }
    val body = when {
        percent -> "$number%"
        symbol != null -> {
            val numberCell = pattern.indexOfFirst { it == '0' || it == '#' }
            val symbolCell = pattern.indexOf(symbol)
            if (symbolCell >= 0 && symbolCell > numberCell) "$number $symbol" else "$symbol$number"
        }
        else -> number
    }
    val wrapped = pattern.contains('(') && pattern.contains(')')
    val explicitMinus = pattern.contains('-')
    val (literalPrefix, literalSuffix) = xlsxQuotedNumberLiterals(section)
    val bodyWithLiterals = "$literalPrefix$body$literalSuffix"
    val shaped = if (wrapped) "($bodyWithLiterals)" else if (explicitMinus) "-$bodyWithLiterals" else bodyWithLiterals
    return if (automaticMinus) "-$shaped" else shaped
}

internal fun xlsxFormatStyledNumber(raw: String, formatCode: String?): String? {
    val code = formatCode?.trim().orEmpty()
    if (code.isEmpty()) return null
    val numeric = raw.toDoubleOrNull() ?: return null
    if (!numeric.isFinite()) return null
    val value = BigDecimal(raw)
    val sections = xlsxSplitFormatSections(code)
    val negative = value.signum() < 0
    val zero = value.signum() == 0
    val useNegative = negative && sections.size >= 2 && sections[1].isNotBlank()
    val useZero = zero && sections.size >= 3 && sections[2].isNotBlank()
    val section = when {
        useZero -> sections[2]
        useNegative -> sections[1]
        else -> sections[0]
    }
    val result = xlsxFormatNumberSection(value.abs(), section, negative && !useNegative)
    if (result != null) return result
    if (useZero) {
        val literal = section.replace("\"", "").replace("\\", "").replace("_", "")
            .replace(Regex("\\[[^]]*]"), "").replace("*", "").trim()
        if (literal.isNotEmpty()) return literal
    }
    return null
}

/** Apply the optional fourth (text) section of a custom number format. */
internal fun xlsxFormatTextSection(text: String, formatCode: String?): String? {
    val code = formatCode?.trim().orEmpty()
    if (code.isEmpty()) return null
    val sections = xlsxSplitFormatSections(code)
    val section = when {
        sections.size >= 4 -> sections[3]
        sections.size == 1 && '@' in sections[0] -> sections[0]
        else -> return null
    }
    if (section.isEmpty()) return null
    val out = StringBuilder()
    var i = 0
    var quoted = false
    while (i < section.length) {
        val ch = section[i]
        if (ch == '"') {
            quoted = !quoted
            i++
            continue
        }
        if (quoted) {
            out.append(ch)
            i++
            continue
        }
        if (ch == '[') {
            while (i < section.length && section[i] != ']') i++
            i++
            continue
        }
        if (ch == '\\' || ch == '_') {
            if (ch == '\\' && i + 1 < section.length) out.append(section[i + 1])
            i += 2
            continue
        }
        if (ch == '*') {
            i += 2
            continue
        }
        out.append(if (ch == '@') text else ch)
        i++
    }
    return out.toString()
}
