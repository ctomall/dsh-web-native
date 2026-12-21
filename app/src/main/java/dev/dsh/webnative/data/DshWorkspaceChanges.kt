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
 * `workspaceFiles/changes` remote stream for one file or directory path.
 *
 * Frames are `{"kind":"ready"}` first, then `{"kind":"change","change":{
 * absolutePath, version }}` or `{absolutePath, absent:true}` for the target or
 * (for a directory) one of its direct children. The Host restarts this stream
 * when the target type changes; callers simply re-subscribe.
 */
class DshWorkspaceChangesClient(
    private val connection: DshConnection,
    private val scopeId: String,
    private val path: String,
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
                val open = JSONObject()
                    .put("type", "open")
                    .put("streamId", streamId)
                    .put("endpoint", "workspaceFiles/changes")
                    .put("payload", JSONObject().put("args", JSONObject()
                        .put("workspaceFileScopeId", scopeId)
                        .put("path", path)))
                webSocket.send(open.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val frame = JSONObject(text)
                    if (frame.optString("streamId") != streamId) return
                    if (frame.optString("type") != "item") return
                    val value = frame.optJSONObject("value") ?: return
                    events.trySend(value)
                    val kind = value.optString("kind")
                    if (kind == "change") {
                        val change = value.optJSONObject("change")
                        // A new target type restarts the generation; our caller
                        // just re-subscribes via its refresh key so the old stream
                        // closing is harmless.
                        Log.i("DshFilesWatch", "change kind=${if (change?.optBoolean("absent") == true) "absent" else "present"} path=$path")
                    }
                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                    Log.w("DshFilesWatch", "bad ws frame: ${t.javaClass.simpleName}: ${t.message}")
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w("DshFilesWatch", "ws failed for $path: ${t.javaClass.simpleName}: ${t.message}")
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
