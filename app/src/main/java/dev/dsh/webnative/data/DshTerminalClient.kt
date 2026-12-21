package dev.dsh.webnative.data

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

private val TERMINAL_OSC = Regex("\u001B\\][^\u0007]*(?:\u0007|\u001B\\\\)")
private val TERMINAL_CHARSET = Regex("\u001B[()][A-Za-z0-9]")

/** Best-effort plain text for the terminal view (no full VT emulation yet). */
fun terminalPlainText(raw: String): String {
    val cleaned = raw.replace(TERMINAL_OSC, "")
        .replace(TERMINAL_CHARSET, "")
        .replace(Regex("\\r+\\n"), "\n")
        .replace("\u0007", "")
    val out = StringBuilder(cleaned.length)
    val line = StringBuilder()
    var cursor = 0
    var i = 0
    while (i < cleaned.length) {
        val ch = cleaned[i]
        if (ch == '\u001B' && i + 1 < cleaned.length && cleaned[i + 1] == '[') {
            var j = i + 2
            while (j < cleaned.length && (cleaned[j].isDigit() || cleaned[j] in ";?!")) j++
            if (j < cleaned.length && cleaned[j] in '@'..'~') {
                val params = cleaned.substring(i + 2, j)
                val arg = params.substringAfterLast(';').trimStart('?', '>', '!').toIntOrNull()
                when (cleaned[j]) {
                    'K' -> when (arg ?: 0) {
                        0 -> if (cursor < line.length) line.delete(cursor, line.length)
                        1 -> {
                            val end = cursor.coerceAtMost(line.length)
                            line.delete(0, end)
                            cursor = 0
                        }
                        2 -> {
                            line.setLength(0)
                            cursor = 0
                        }
                    }
                    'G' -> cursor = ((arg ?: 1) - 1).coerceIn(0, line.length)
                    'C' -> cursor = (cursor + (arg ?: 1)).coerceAtMost(line.length)
                    'D' -> cursor = (cursor - (arg ?: 1)).coerceAtLeast(0)
                    'J' -> when (arg ?: 0) {
                        0 -> if (cursor < line.length) line.delete(cursor, line.length)
                        1 -> {
                            out.setLength(0)
                            line.delete(0, cursor.coerceAtMost(line.length))
                            cursor = 0
                        }
                        2, 3 -> {
                            out.setLength(0)
                            line.setLength(0)
                            cursor = 0
                        }
                    }
                }
                i = j + 1
                continue
            }
        }
        when (ch) {
            '\n' -> {
                out.append(line).append('\n')
                line.setLength(0)
                cursor = 0
            }
            '\r' -> cursor = 0 // carriage return only moves left; following bytes overwrite the line
            '\b' -> if (cursor > 0) {
                line.deleteCharAt(cursor - 1)
                cursor -= 1
            }
            else -> {
                if (cursor < line.length) line.setCharAt(cursor, ch) else line.append(ch)
                cursor += 1
            }
        }
        i += 1
    }
    out.append(line)
    return out.toString()
}
