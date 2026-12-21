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
 * `workspace/follow` WebSocket reader. By default it forwards the baseline
 * payload ({items:[{workspaceId,title,path,...}],...}) and then closes.
 * With [closeAfterBaseline] = false it stays subscribed and forwards every
 * `value` frame (baseline, pinned, archived, upsert, remove, order) in order.
 */
class DshWorkspaceClient(
    private val connection: DshConnection,
    private val closeAfterBaseline: Boolean = true,
) {
    val baselines = Channel<JSONObject>(Channel.UNLIMITED)
    private val streamId = UUID.randomUUID().toString()
    private val client = OkHttpClient.Builder().pingInterval(20, TimeUnit.SECONDS).build()
    private var socket: WebSocket? = null
    private var finished = false

    fun connect() {
        val base = connection.baseUrl.trimEnd('/')
        val wsBase = when {
            base.startsWith("https://") -> "wss://" + base.removePrefix("https://")
            base.startsWith("http://") -> "ws://" + base.removePrefix("http://")
            else -> base
        }
        val request = Request.Builder().url("$wsBase/api/remote.mux")
            .header("Cookie", connection.cookie).build()
        socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val open = JSONObject()
                    .put("type", "open")
                    .put("streamId", streamId)
                    .put("endpoint", "workspace/follow")
                    .put("payload", JSONObject().put("args", JSONObject()))
                webSocket.send(open.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val frame = JSONObject(text)
                    if (frame.optString("streamId") != streamId) return
                    if (frame.optString("type") != "item") return
                    val value = frame.optJSONObject("value") ?: return
                    val type = value.optString("type")
                    if (type == "baseline") {
                        baselines.trySend(value)
                        // One-shot callers close after the baseline so the host
                        // does not keep a subscriber socket open for the app.
                        if (closeAfterBaseline) close()
                    } else if (!closeAfterBaseline) {
                        baselines.trySend(value)
                    }
                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                    Log.w("DshWorkspace", "bad ws frame: ${t.javaClass.simpleName}: ${t.message}")
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w("DshWorkspace", "ws failed: ${t.javaClass.simpleName}: ${t.message}")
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
            baselines.close()
            client.dispatcher.executorService.shutdown()
        }
    }

    fun close() {
        if (finished) return
        finished = true
        runCatching { socket?.close(1000, "baseline received") }
        baselines.close()
        client.dispatcher.executorService.shutdown()
    }
}
