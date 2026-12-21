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
 * `terminal/watch` remote stream for one Session.
 *
 * Streams the Session's retained terminals as whole sets (current set, then a
 * new set after creation/removal/any published state change). We only need a
 * signal here; the caller re-fetches `terminal/list` to reuse its parser.
 */
class DshTerminalWatchClient(
    private val connection: DshConnection,
    private val sessionId: String,
) {
    val events = Channel<Unit>(Channel.UNLIMITED)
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
                val open = JSONObject()
                    .put("type", "open")
                    .put("streamId", streamId)
                    .put("endpoint", "terminal/watch")
                    .put("payload", JSONObject().put("args", JSONObject().put("sessionId", sessionId)))
                webSocket.send(open.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val frame = JSONObject(text)
                    if (frame.optString("streamId") != streamId) return
                    if (frame.optString("type") != "item") return
                    events.trySend(Unit)
                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                    Log.w("DshTerminalWatch", "bad ws frame: ${t.javaClass.simpleName}: ${t.message}")
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w("DshTerminalWatch", "ws failed session=$sessionId: ${t.javaClass.simpleName}: ${t.message}")
                finish()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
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
