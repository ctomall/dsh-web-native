package dev.dsh.webnative.data

import java.text.Normalizer

import android.util.Log
import kotlinx.coroutines.channels.Channel
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Bidirectional terminal attach stream on /api/remote.mux.
 *
 * The Host sends snapshot/output/state values. Input is an item frame with
 * {type:"write", sequence, data, typed:true}; sequence follows the last
 * Host frame sequence. ANSI text is returned raw and rendered by the UI.
 */
class DshTerminalClient(
    private val connection: DshConnection,
    private val agentId: String,
    private val terminalId: String,
) {
    val frames = Channel<JSONObject>(Channel.UNLIMITED)
    private val streamId = UUID.randomUUID().toString()
    private val client = OkHttpClient.Builder().pingInterval(20, TimeUnit.SECONDS).build()
    private var socket: WebSocket? = null
    private var finished = false
    // Uplink write sequence is a client-side counter starting at 1; it is
    // independent from the Host's snapshot/output sequence.
    private var nextSequence = 1

    fun connect() {
        val base = connection.baseUrl.trimEnd('/')
        val wsBase = when {
            base.startsWith("https://") -> "wss://" + base.removePrefix("https://")
            base.startsWith("http://") -> "ws://" + base.removePrefix("http://")
            else -> base
        }
        val request = Request.Builder()
            .url("$wsBase/api/remote.mux")
            .header("Cookie", connection.cookie)
            .build()
        socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.i("DshTerminal", "ws open terminal=$terminalId")
                val value = JSONObject().put("type", "open").put("streamId", streamId)
                    .put("endpoint", "terminal/attach")
                    .put("payload", JSONObject().put("args", JSONObject().put("agentId", agentId).put("id", terminalId)))
                webSocket.send(value.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val frame = JSONObject(text)
                    if (frame.optString("streamId") != streamId) return
                    if (frame.optString("type") != "item") {
                        Log.w("DshTerminal", "non-item: ${text.take(300)}")
                        return
                    }
                    val value = frame.optJSONObject("value") ?: return
                    val sequence = value.optInt("sequence", -1)
                    if (value.optString("type") == "snapshot") {
                        Log.i("DshTerminal", "snapshot sequence=$sequence screen=${value.optString("screen").length} chars")
                    } else if (value.optString("type") == "output") {
                        Log.i("DshTerminal", "output sequence=$sequence chars=${value.optString("data").length}")
                    } else {
                        Log.i("DshTerminal", "value type=${value.optString("type")} sequence=$sequence")
                    }
                    frames.trySend(value)
                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                    Log.w("DshTerminal", "bad terminal frame: ${t.javaClass.simpleName}: ${t.message}")
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w("DshTerminal", "ws failed: ${t.javaClass.simpleName}: ${t.message} status=${response?.code}")
                finish()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.i("DshTerminal", "ws closed code=$code reason=$reason")
                finish()
            }
        })
    }

    fun writeText(data: String): Boolean {
        if (finished) return false
        val s: Int
        synchronized(this) { s = nextSequence++ }
        val value = JSONObject()
            .put("type", "write")
            .put("sequence", s)
            .put("data", data)
            .put("typed", true)
        val frame = JSONObject().put("type", "item").put("streamId", streamId).put("value", value)
        Log.i("DshTerminal", "write seq=$s chars=${data.length}")
        return socket?.send(frame.toString()) ?: false
    }

    private fun finish() {
        if (!finished) {
            finished = true
            frames.close()
            client.dispatcher.executorService.shutdown()
        }
    }

    fun close() {
        if (finished) return
        finished = true
        runCatching { socket?.close(1000, "leave") }
        frames.close()
        client.dispatcher.executorService.shutdown()
    }
}

private val TERMINAL_OSC = Regex("\u001B\\][\\s\\S]*?(?:\u0007|\u001B\\\\|\\z)")
private val TERMINAL_STRING_CONTROL = Regex("\u001B[P^_X][\\s\\S]*?(?:\u0007|\u001B\\\\|\\z)")
private val TERMINAL_CHARSET = Regex("\u001B[()][A-Za-z0-9]")
private const val TERMINAL_WIDE_CONTINUATION = '\u0000'

/**
 * Terminal cells for the common East Asian wide/fullwidth BMP characters.
 * Surrogate pairs (emoji) and zero-width combining marks are still not cell-aware.
 */
private fun isTerminalWideChar(ch: Char): Boolean {
    val c = ch.code
    return c in 0x1100..0x115F || c == 0x2329 || c == 0x232A ||
        c in 0x2E80..0x303E || c in 0x3040..0xA4CF || c in 0xAC00..0xD7A3 ||
        c in 0xF900..0xFAFF || c in 0xFE10..0xFE19 || c in 0xFE30..0xFE6F ||
        c in 0xFF01..0xFF60 || c in 0xFFE0..0xFFE6
}

/** Blank an orphaned half of a wide character after a cell-level edit. */
private fun normalizeTerminalWideCells(line: StringBuilder) {
    var i = 0
    while (i < line.length) {
        val ch = line[i]
        if (ch == TERMINAL_WIDE_CONTINUATION) {
            line.setCharAt(i, ' ')
            i++
        } else if (Character.isHighSurrogate(ch)) {
            if (i + 1 < line.length && Character.isLowSurrogate(line[i + 1])) i += 2
            else {
                line.setCharAt(i, ' ')
                i++
            }
        } else if (Character.isLowSurrogate(ch)) {
            line.setCharAt(i, ' ')
            i++
        } else if (isTerminalWideChar(ch) && i + 1 < line.length && line[i + 1] == TERMINAL_WIDE_CONTINUATION) {
            i += 2
        } else if (isTerminalWideChar(ch)) {
            line.setCharAt(i, ' ')
            i++
        } else {
            i++
        }
    }
}

private fun isTerminalZeroWidth(codePoint: Int): Boolean {
    val type = Character.getType(codePoint)
    if (type == Character.NON_SPACING_MARK.toInt() ||
        type == Character.ENCLOSING_MARK.toInt() ||
        type == Character.COMBINING_SPACING_MARK.toInt()
    ) return true
    return codePoint in 0x200B..0x200D || codePoint == 0x2060 || codePoint == 0xFEFF ||
        codePoint in 0xFE00..0xFE0F || codePoint in 0xE0100..0xE01EF
}

/** Best-effort plain text for the terminal view (no full VT emulation yet). */
fun terminalPlainText(raw: String, columns: Int = 0): String {
    val withC1 = raw
        .replace("\u009B", "\u001B[")
        .replace("\u009D", "\u001B]")
        .replace("\u009C", "\u001B\\")
        .replace("\u0090", "\u001BP")
        .replace("\u0098", "\u001BX")
        .replace("\u009E", "\u001B^")
        .replace("\u009F", "\u001B_")
        .replace("\u0084", "\u001B\u0044")
        .replace("\u0085", "\u001B\u0045")
        .replace("\u008D", "\u001B\u004D")
        .replace("\u0000", "")
        .replace("\u007F", "")
    val cleaned = Normalizer.normalize(withC1.replace(TERMINAL_STRING_CONTROL, "").replace(TERMINAL_OSC, "")
        .replace(TERMINAL_CHARSET, "")
        .replace("\u001B\\", "")
        .replace(Regex("\\r+\\n"), "\n")
        .replace("\u0007", ""), Normalizer.Form.NFC)
    val rows = mutableListOf(StringBuilder())
    var row = 0
    var col = 0
    var savedRow = 0
    var savedCol = 0
    var alternateScreen = false
    var savedMainRows = mutableListOf<StringBuilder>()
    var savedMainRow = 0
    var savedMainCol = 0
    var scrollTop = 0
    var scrollBottom: Int? = null
    var savedMainScrollTop = 0
    var savedMainScrollBottom: Int? = null
    var autoWrap = true
    var insertMode = false
    fun ensureRow(index: Int) {
        while (rows.size <= index) rows.add(StringBuilder())
    }
    fun regionBounds(): Pair<Int, Int> {
        val top = scrollTop.coerceIn(0, rows.lastIndex)
        val bottom = (scrollBottom ?: rows.lastIndex).coerceIn(top, rows.lastIndex)
        return top to bottom
    }
    fun scrollRegionUp(count: Int) {
        val (top, bottom) = regionBounds()
        repeat(count.coerceIn(1, bottom - top + 1)) {
            rows.removeAt(top)
            rows.add(bottom, StringBuilder())
        }
    }
    fun scrollRegionDown(count: Int) {
        val (top, bottom) = regionBounds()
        repeat(count.coerceIn(1, bottom - top + 1)) {
            rows.removeAt(bottom)
            rows.add(top, StringBuilder())
        }
    }
    fun advanceLine() {
        val bottom = scrollBottom
        if (bottom != null && row >= bottom) {
            val (top, safeBottom) = regionBounds()
            rows.removeAt(top)
            rows.add(safeBottom, StringBuilder())
            row = safeBottom
        } else {
            row += 1
            ensureRow(row)
        }
        col = 0
    }
    var lastPrinted: String? = null
    fun emitPrinted(text: String) {
        val cp = Character.codePointAt(text, 0)
        val count = Character.charCount(cp)
        val width = if (count == 2 || isTerminalWideChar(text[0])) 2 else 1
        if (columns > 0 && autoWrap && col + width > columns && col > 0) advanceLine()
        val line = rows[row]
        while (line.length < col) line.append(' ')
        if (insertMode) {
            repeat(width) { line.insert(col, ' ') }
            if (columns > 0 && line.length > columns) line.setLength(columns)
        }
        if (count == 2) {
            if (col < line.length) line.setCharAt(col, text[0]) else line.append(text[0])
            if (col + 1 < line.length) line.setCharAt(col + 1, text[1]) else line.append(text[1])
        } else if (isTerminalWideChar(text[0])) {
            if (col < line.length) line.setCharAt(col, text[0]) else line.append(text[0])
            if (col + 1 < line.length) line.setCharAt(col + 1, TERMINAL_WIDE_CONTINUATION)
            else line.append(TERMINAL_WIDE_CONTINUATION)
        } else {
            if (col < line.length) line.setCharAt(col, text[0]) else line.append(text[0])
        }
        col += width
    }
    val customTabStops = sortedSetOf<Int>()
    val clearedDefaultTabStops = mutableSetOf<Int>()
    var defaultTabStops = true
    fun nextTabStop(from: Int): Int? {
        var best: Int? = null
        if (defaultTabStops) {
            var candidate = ((from / 8) + 1) * 8
            var skipped = 0
            while (candidate in clearedDefaultTabStops && skipped < clearedDefaultTabStops.size) {
                candidate += 8
                skipped++
            }
            if (candidate !in clearedDefaultTabStops) best = candidate
        }
        for (stop in customTabStops) {
            if (stop > from && (best == null || stop < best)) best = stop
        }
        return best
    }
    fun previousTabStop(from: Int): Int? {
        var best: Int? = null
        if (defaultTabStops && from > 0) {
            var candidate = ((from - 1) / 8) * 8
            var skipped = 0
            while (candidate > 0 && candidate in clearedDefaultTabStops && skipped < clearedDefaultTabStops.size) {
                candidate -= 8
                skipped++
            }
            if (candidate > 0 && candidate !in clearedDefaultTabStops) best = candidate
        }
        for (stop in customTabStops) {
            if (stop < from && (best == null || stop > best)) best = stop
        }
        return best ?: if (from > 0) 0 else null
    }
    var i = 0
    while (i < cleaned.length) {
        val ch = cleaned[i]
        if (ch == '\u001B' && i + 1 < cleaned.length && (cleaned[i + 1] == '7' || cleaned[i + 1] == '8')) {
            if (cleaned[i + 1] == '7') {
                savedRow = row
                savedCol = col
            } else {
                row = savedRow.coerceIn(0, 2000)
                col = savedCol.coerceIn(0, 2000)
                ensureRow(row)
            }
            i += 2
            continue
        }
        if (ch == '\u001B' && i + 1 < cleaned.length && cleaned[i + 1] == 'c') {
            rows.clear()
            rows.add(StringBuilder())
            row = 0
            col = 0
            savedRow = 0
            savedCol = 0
            alternateScreen = false
            savedMainRows.clear()
            savedMainRow = 0
            savedMainCol = 0
            scrollTop = 0
            scrollBottom = null
            savedMainScrollTop = 0
            savedMainScrollBottom = null
            autoWrap = true
            insertMode = false
            lastPrinted = null
            defaultTabStops = true
            customTabStops.clear()
            clearedDefaultTabStops.clear()
            i += 2
            continue
        }
        if (ch == '\u001B' && i + 1 < cleaned.length &&
            (cleaned[i + 1] == 'D' || cleaned[i + 1] == 'E' || cleaned[i + 1] == 'M')) {
            val previousColumn = col
            if (cleaned[i + 1] == 'M') {
                val (top, _) = regionBounds()
                if (row <= top) {
                    if (scrollBottom == null && top == 0) {
                        // With no explicit scrolling region the terminal has
                        // screen rows below the last used one; reverse index at
                        // the top shifts content down instead of discarding it.
                        rows.add(0, StringBuilder())
                        row = 0
                    } else {
                        scrollRegionDown(1)
                        row = top
                    }
                } else {
                    row -= 1
                }
            } else {
                advanceLine()
                if (cleaned[i + 1] == 'D') {
                    col = previousColumn.coerceAtMost(
                        if (columns > 0) (columns - 1).coerceAtLeast(0) else 2000,
                    )
                }
            }
            i += 2
            continue
        }
        if (ch == '\u001B' && i + 1 < cleaned.length && cleaned[i + 1] == 'H') {
            if (col > 0) {
                if (defaultTabStops && col % 8 == 0) {
                    clearedDefaultTabStops.remove(col)
                } else {
                    customTabStops.add(col)
                }
            }
            i += 2
            continue
        }
        if (ch == '\u001B' && i + 1 < cleaned.length && cleaned[i + 1] == '[') {
            var j = i + 2
            while (j < cleaned.length && (cleaned[j].isDigit() || cleaned[j] in ";?!")) j++
            if (j < cleaned.length && cleaned[j] in '@'..'~') {
                val params = cleaned.substring(i + 2, j)
                val arg = params.substringAfterLast(';').trimStart('?', '>', '!').toIntOrNull()
                when (cleaned[j]) {
                    'K' -> when (arg ?: 0) {
                        0 -> if (col < rows[row].length) rows[row].delete(col, rows[row].length)
                        1 -> {
                            val end = col.coerceAtMost(rows[row].length)
                            rows[row].delete(0, end)
                            col = 0
                        }
                        2 -> {
                            rows[row].setLength(0)
                            col = 0
                        }
                    }
                    'G' -> col = ((arg ?: 1) - 1).coerceIn(
                        0,
                        if (columns > 0) (columns - 1).coerceAtLeast(0) else 2000,
                    )
                    '`' -> col = ((arg ?: 1) - 1).coerceIn(
                        0,
                        if (columns > 0) (columns - 1).coerceAtLeast(0) else 2000,
                    )
                    'C' -> col = (col + (arg ?: 1)).coerceAtMost(
                        if (columns > 0) (columns - 1).coerceAtLeast(0) else 2000,
                    )
                    'a' -> col = (col + (arg ?: 1)).coerceAtMost(
                        if (columns > 0) (columns - 1).coerceAtLeast(0) else 2000,
                    )
                    'D' -> col = (col - (arg ?: 1)).coerceAtLeast(0)
                    'J' -> when (arg ?: 0) {
                        0 -> {
                            if (col < rows[row].length) rows[row].delete(col, rows[row].length)
                            for (r in row + 1 until rows.size) rows[r].setLength(0)
                        }
                        1 -> {
                            for (r in 0 until row) rows[r].setLength(0)
                            rows[row].delete(0, col.coerceAtMost(rows[row].length))
                            col = 0
                        }
                        2, 3 -> {
                            rows.clear()
                            rows.add(StringBuilder())
                            row = 0
                            col = 0
                        }
                    }
                    'A' -> row = (row - (arg ?: 1)).coerceAtLeast(0)
                    'B' -> {
                        row = (row + (arg ?: 1)).coerceAtMost(2000)
                        ensureRow(row)
                    }
                    'e' -> {
                        row = (row + (arg ?: 1)).coerceAtMost(2000)
                        ensureRow(row)
                    }
                    'E' -> {
                        row = (row + (arg ?: 1)).coerceAtMost(2000)
                        ensureRow(row)
                        col = 0
                    }
                    'F' -> {
                        row = (row - (arg ?: 1)).coerceAtLeast(0)
                        col = 0
                    }
                    'I' -> {
                        val count = (arg ?: 1).coerceIn(1, 1_000)
                        var target = col
                        repeat(count) {
                            val next = nextTabStop(target) ?: return@repeat
                            target = next
                        }
                        val bounded = if (columns > 0) target.coerceAtMost(columns) else target
                        val line = rows[row]
                        while (line.length < bounded) line.append(' ')
                        col = bounded
                    }
                    'Z' -> {
                        val count = (arg ?: 1).coerceIn(1, 1_000)
                        var target = col
                        repeat(count) {
                            val previous = previousTabStop(target) ?: return@repeat
                            target = previous
                        }
                        col = target
                    }
                    'g' -> when (arg ?: 0) {
                        0 -> if (col > 0) {
                            if (defaultTabStops && col % 8 == 0) clearedDefaultTabStops.add(col)
                            customTabStops.remove(col)
                        }
                        3 -> {
                            defaultTabStops = false
                            customTabStops.clear()
                            clearedDefaultTabStops.clear()
                        }
                    }
                    'H', 'f' -> {
                        val parts = params.split(';')
                        row = ((parts.getOrNull(0)?.toIntOrNull() ?: 1) - 1).coerceIn(0, 2000)
                        col = ((parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1).coerceIn(
                            0,
                            if (columns > 0) (columns - 1).coerceAtLeast(0) else 2000,
                        )
                        ensureRow(row)
                    }
                    'd' -> {
                        row = ((arg ?: 1) - 1).coerceIn(0, 2000)
                        ensureRow(row)
                    }
                    'r' -> {
                        val parts = params.split(';')
                        val top = ((parts.getOrNull(0)?.toIntOrNull() ?: 1) - 1).coerceIn(0, 2000)
                        val bottom = ((parts.getOrNull(1)?.toIntOrNull() ?: rows.size.coerceAtLeast(1)) - 1)
                            .coerceIn(top, 2000)
                        scrollTop = top
                        scrollBottom = bottom
                        ensureRow(bottom)
                        row = row.coerceIn(0, bottom)
                    }
                    'S' -> scrollRegionUp(arg ?: 1)
                    'T' -> scrollRegionDown(arg ?: 1)
                    'L' -> {
                        val (top, bottom) = regionBounds()
                        if (row in top..bottom) {
                            repeat((arg ?: 1).coerceIn(1, bottom - row + 1)) {
                                rows.removeAt(bottom)
                                rows.add(row, StringBuilder())
                            }
                        }
                    }
                    'M' -> {
                        val (top, bottom) = regionBounds()
                        if (row in top..bottom) {
                            repeat((arg ?: 1).coerceIn(1, bottom - row + 1)) {
                                rows.removeAt(row)
                                rows.add(bottom, StringBuilder())
                            }
                        }
                    }
                    's' -> {
                        savedRow = row
                        savedCol = col
                    }
                    'u' -> {
                        row = savedRow.coerceIn(0, 2000)
                        col = savedCol.coerceIn(0, 2000)
                        ensureRow(row)
                    }
                    'b' -> {
                        val previous = lastPrinted
                        if (previous != null) repeat((arg ?: 1).coerceIn(1, 10_000)) {
                            emitPrinted(previous)
                        }
                    }
                    'X' -> {
                        val line = rows[row]
                        val end = (col + (arg ?: 1)).coerceAtMost(line.length)
                        for (k in col until end) line.setCharAt(k, ' ')
                    }
                    'P' -> {
                        val line = rows[row]
                        val end = (col + (arg ?: 1)).coerceAtMost(line.length)
                        if (col < line.length) line.delete(col, end)
                    }
                    '@' -> {
                        val line = rows[row]
                        if (col < line.length) repeat(arg ?: 1) { line.insert(col, ' ') }
                    }
                    'h', 'l' -> {
                        if (params == "?7") {
                            autoWrap = cleaned[j] == 'h'
                        } else if (params == "4") {
                            insertMode = cleaned[j] == 'h'
                        } else if (params == "?1049" || params == "?1047" || params == "?47") {
                            if (cleaned[j] == 'h' && !alternateScreen) {
                                savedMainRows = rows.map { StringBuilder(it) }.toMutableList()
                                savedMainRow = row
                                savedMainCol = col
                                savedMainScrollTop = scrollTop
                                savedMainScrollBottom = scrollBottom
                                rows.clear()
                                rows.add(StringBuilder())
                                row = 0
                                col = 0
                                scrollTop = 0
                                scrollBottom = null
                                alternateScreen = true
                            } else if (cleaned[j] == 'l' && alternateScreen) {
                                rows.clear()
                                rows.addAll(savedMainRows)
                                if (rows.isEmpty()) rows.add(StringBuilder())
                                row = savedMainRow.coerceIn(0, rows.size - 1)
                                col = savedMainCol
                                scrollTop = savedMainScrollTop
                                scrollBottom = savedMainScrollBottom
                                alternateScreen = false
                            }
                        }
                    }
                }
                i = j + 1
                continue
            }
        }
        if (ch == '\u001B') {
            if (i + 1 >= cleaned.length) {
                i += 1
                continue
            }
            if (cleaned[i + 1] == '[') {
                i = cleaned.length
                continue
            }
            var j = i + 1
            while (j < cleaned.length && cleaned[j] in '\u0020'..'\u002F') j++
            if (j >= cleaned.length) {
                i = cleaned.length
                continue
            }
            i = if (cleaned[j] in '\u0030'..'\u007E') j + 1 else i + 1
            continue
        }
        when (ch) {
            '\n' -> {
                advanceLine()
            }
            '\r' -> col = 0 // carriage return only moves left; following bytes overwrite the line
            '\t' -> {
                // Horizontal tab advances to the next configured or default 8-column stop.
                val next = nextTabStop(col)
                if (next != null) {
                    val target = if (columns > 0) next.coerceAtMost(columns) else next
                    val line = rows[row]
                    while (line.length < target) line.append(' ')
                    col = target
                }
            }
            '\b' -> if (col > 0) {
                val line = rows[row]
                if (col >= 2 && col - 1 < line.length && Character.isLowSurrogate(line[col - 1]) &&
                    Character.isHighSurrogate(line[col - 2])) {
                    line.delete(col - 2, col)
                    col -= 2
                } else if (col >= 2 && col - 1 < line.length &&
                    line[col - 1] == TERMINAL_WIDE_CONTINUATION && isTerminalWideChar(line[col - 2])) {
                    line.delete(col - 2, col)
                    col -= 2
                } else {
                    if (col - 1 < line.length) line.deleteCharAt(col - 1)
                    col -= 1
                }
            }
            else -> {
                val codePoint = Character.codePointAt(cleaned, i)
                val charCount = Character.charCount(codePoint)
                if (isTerminalZeroWidth(codePoint)) {
                    i += charCount
                    continue
                }
                if (Character.isISOControl(codePoint)) {
                    i += charCount
                    continue
                }
                val text = cleaned.substring(i, i + charCount)
                emitPrinted(text)
                lastPrinted = text
                if (charCount == 2) i++
            }
        }
        i += 1
    }
    return rows.joinToString("\n") {
        normalizeTerminalWideCells(it)
        it.toString().replace(TERMINAL_WIDE_CONTINUATION.toString(), "")
    }
}
