package dev.dsh.webnative.ui.panels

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
