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
 * Minimal DSH realtime client for one Session's `session/follow` stream.
 *
 * Frames on `/api/remote.mux` are JSON; the Host answers an `open` request
 * with `item` frames whose `value.type == "event"` carries the same
 * {type,seq,time,data} event that `session/page` returns. This first version
 * only forwards those persisted events; assistant-stream text frames and
 * reconnection are not consumed yet.
 */
class DshRealtimeClient(
    private val connection: DshConnection,
    private val sessionId: String,
) {
    val events = Channel<JSONObject>(Channel.UNLIMITED)
    private val streamId = UUID.randomUUID().toString()
    private val client = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .build()
    private var socket: WebSocket? = null
    private var finished = false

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
                Log.i("DshRealtime", "ws open for $sessionId")
                val args = JSONObject().put(
                    "request",
                    JSONObject()
                        .put("address", JSONObject().put("kind", "session").put("sessionId", sessionId))
                        .put("activate", true)
                        .put("assistantStream", true)
                        .put("maxMessages", 500)
                        .put("turnWindow", JSONObject().put("minMessages", 50).put("minTurns", 2)),
                )
                val open = JSONObject()
                    .put("type", "open")
                    .put("streamId", streamId)
                    .put("endpoint", "session/follow")
                    .put("payload", JSONObject().put("args", args))
                webSocket.send(open.toString())
                // Signal the consumer so it can re-sync history after every
                // (re)connect: the follow stream does not replay events missed
                // while the socket was down.
                events.trySend(JSONObject().put("type", "ws-open"))
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val frame = JSONObject(text)
                    if (frame.optString("streamId") != streamId) return
                    if (frame.optString("type") != "item") return
                    val value = frame.optJSONObject("value") ?: return
                    val type = value.optString("type")
                    if (type == "event" || type == "assistant-stream") {
                        events.trySend(value)
                    }
                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                    Log.w("DshRealtime", "bad ws frame: ${t.javaClass.simpleName}: ${t.message}")
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w("DshRealtime", "ws failed: ${t.javaClass.simpleName}: ${t.message} status=${response?.code}")
                finish()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.i("DshRealtime", "ws closed code=$code reason=$reason")
                finish()
            }
        })
    }

    private fun finish() {
        if (!finished) {
            finished = true
            events.close()
            client.dispatcher.executorService.shutdown()
        }
    }

    fun close() {
        if (finished) return
        finished = true
        runCatching { socket?.close(1000, "leave") }
        events.close()
        client.dispatcher.executorService.shutdown()
    }
}

fun dshHistoryRecordFromRealtimeEvent(event: JSONObject): DshHistoryRecord =
    DshHistoryRecord(
        seq = event.optLong("seq"),
        time = event.optLong("time"),
        type = event.optString("type"),
        data = event.optJSONObject("data") ?: JSONObject(),
    )

/** The visible text carried by one transient assistant stream chunk. */
fun assistantStreamTextChunk(chunk: JSONObject): String {
    val rawTexts = chunk.optJSONArray("texts")
    val texts = if (rawTexts == null) null else (0 until rawTexts.length()).map { rawTexts.optString(it) }
    return assistantStreamTextChunk(chunk.optString("type"), chunk.optString("text"), texts)
}

internal fun assistantStreamTextChunk(type: String, text: String, texts: List<String>? = null): String =
    when (type) {
        "text-delta" -> text
        "text-chunks" -> texts.orEmpty().joinToString("")
        else -> ""
    }

/** Exponential reconnect backoff: 2s,4s,8s,16s,30s (cap), reset after any frame. */
internal fun realtimeReconnectDelayMs(attempt: Int): Long {
    val normalized = attempt.coerceIn(1, 6)
    return (2000L shl (normalized - 1)).coerceAtMost(30_000L)
}
