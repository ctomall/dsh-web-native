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
private val TERMINAL_CSI = Regex("\u001B\\[[0-9;?]*[ -/]*[@-~]")
private val TERMINAL_CHARSET = Regex("\u001B[()][A-Za-z0-9]")

/** Best-effort plain text for the terminal view (no full VT emulation yet). */
fun terminalPlainText(raw: String): String {
    val cleaned = raw.replace(TERMINAL_OSC, "")
        .replace(TERMINAL_CSI, "")
        .replace(TERMINAL_CHARSET, "")
        .replace(Regex("\\r+\\n"), "\n")
        .replace("\u0007", "")
    val out = StringBuilder(cleaned.length)
    val line = StringBuilder()
    for (ch in cleaned) {
        when (ch) {
            '\n' -> {
                out.append(line).append('\n')
                line.setLength(0)
            }
            '\r' -> line.setLength(0) // carriage return moves to column 0; later bytes overwrite this line
            '\b' -> if (line.isNotEmpty()) line.setLength(line.length - 1)
            else -> line.append(ch)
        }
    }
    out.append(line)
    return out.toString()
}
