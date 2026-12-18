package dev.dsh.webnative.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Minimal native client for the DSH Web host.
 *
 * The web client speaks a JSON-RPC-like envelope over plain HTTP POSTs:
 * `{"type":"client-request","rpcId":"<uuid>","method":"session/list",
 * "payload":{"args":{"_request":{}}}}`, answered by `server-response` with
 * `result.ok` / `result.value`. Authentication is the HttpOnly
 * `dsh-auth-*` cookie issued after the browser enters via its tokenised URL.
 *
 * Verified against the isolated reference host in docs/BACKEND-RESEARCH.md.
 */
class DshApiClient(private val connection: DshConnection) {

    suspend fun listSessions(): List<DshSessionSummary> = withContext(Dispatchers.IO) {
        val value = rpc("session/list", JSONObject().put("_request", JSONObject()))
        val items = value.optJSONArray("items") ?: JSONArray()
        buildList {
            for (i in 0 until items.length()) {
                add(parseSession(items.getJSONObject(i)))
            }
        }
    }

    private fun rpc(method: String, args: JSONObject): JSONObject {
        val endpoint = URL(connection.baseUrl.trimEnd('/') + "/api/" + method)
        val conn = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Cookie", connection.cookie)
        }
        try {
            val request = JSONObject()
                .put("type", "client-request")
                .put("rpcId", UUID.randomUUID().toString())
                .put("method", method)
                .put("payload", JSONObject().put("args", args))
            conn.outputStream.use { it.write(request.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                throw IOException("HTTP $code: ${text.take(200)}")
            }
            if (!text.trimStart().startsWith("{")) {
                throw IOException("Unexpected DSH response: ${text.take(120)}")
            }
            val envelope = JSONObject(text)
            val result = envelope.optJSONObject("result") ?: throw IOException("DSH response missing result")
            if (!result.optBoolean("ok", false)) {
                throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
            }
            return result.optJSONObject("value") ?: JSONObject()
        } finally {
            conn.disconnect()
        }
    }

    private fun parseSession(o: JSONObject): DshSessionSummary {
        val values = o.optJSONObject("projections")?.optJSONObject("values")
        val title = (values?.opt("title") as? String)?.takeIf { it.isNotBlank() }
        val tokens = values?.optJSONObject("tokenUsage")
        val rawGoal = values?.optJSONObject("goal")
        val goal = rawGoal?.optJSONObject("goal") ?: rawGoal
        return DshSessionSummary(
            sessionId = o.optString("sessionId"),
            title = title,
            cwd = o.optString("cwd").takeIf { it.isNotBlank() },
            updatedAt = o.optLong("updatedAt"),
            running = o.optBoolean("running", false),
            blank = o.optBoolean("blank", false),
            agentPreset = (values?.opt("agentPreset") as? String)?.takeIf { it.isNotBlank() },
            goalObjective = (goal?.opt("objective") as? String)?.takeIf { it.isNotBlank() },
            uncachedInputTokens = tokens?.optLong("uncachedInputTokens", 0) ?: 0,
            outputTokens = tokens?.optLong("outputTokens", 0) ?: 0,
            cacheReadTokens = tokens?.optLong("cacheReadTokens", 0) ?: 0,
        )
    }
}
