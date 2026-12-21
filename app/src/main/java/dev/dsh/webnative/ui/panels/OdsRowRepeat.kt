package dev.dsh.webnative.ui.panels

/** Maximum preview rows emitted for one ODS sheet. */
internal const val ODS_PREVIEW_MAX_ROWS = 200

/**
 * How many times a non-blank ODS row should be emitted, respecting the
 * preview row budget. Empty rows are skipped by the caller.
 */
internal fun odsRepeatedRowCount(
    requested: Int,
    alreadyEmitted: Int,
    maxRows: Int = ODS_PREVIEW_MAX_ROWS,
): Int = requested.coerceAtLeast(1).coerceAtMost((maxRows - alreadyEmitted).coerceAtLeast(0))
