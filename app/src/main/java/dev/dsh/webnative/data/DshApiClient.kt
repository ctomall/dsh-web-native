package dev.dsh.webnative.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

/**
 * HttpURLConnection's blocking reads ignore coroutine cancellation. Watch the
 * calling Job's cancelling state on an independent scope so we can disconnect
 * the socket promptly, not only after the blocked call eventually returns.
 */
internal fun watchHttpCancellation(job: kotlinx.coroutines.Job?, disconnect: () -> Unit): kotlinx.coroutines.Job? {
    if (job == null) return null
    return CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
        while (job.isActive) delay(25)
        if (job.isCancelled) runCatching { disconnect() }
    }
}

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

    /**
     * `session/projections` for one session: real title, goal objective,
     * sessionStats, tokenUsage, contextPressure and permissions.
     */
    suspend fun sessionProjections(sessionId: String): DshProjectionSummary = withContext(Dispatchers.IO) {
        val value = rpc(
            "session/projections",
            JSONObject().put("request", JSONObject().put("sessionId", sessionId)),
        )
        val values = value.optJSONObject("values") ?: JSONObject()
        val stats = values.optJSONObject("sessionStats")
        val usage = values.optJSONObject("tokenUsage")
        val pressure = values.optJSONObject("contextPressure")
        val rawGoal = values.optJSONObject("goal")
        val goal = rawGoal?.optJSONObject("goal") ?: rawGoal
        val modelSelection = values.optJSONObject("modelSelection")
        val selectedModel = modelSelection?.optJSONObject("next") ?: modelSelection?.optJSONObject("lastUsed")
        DshProjectionSummary(
            title = (values.opt("title") as? String)?.takeIf { it.isNotBlank() },
            goalObjective = (goal?.opt("objective") as? String)?.takeIf { it.isNotBlank() },
            turns = stats?.optInt("turns", 0) ?: 0,
            steps = stats?.optInt("steps", 0) ?: 0,
            decodeTokens = stats?.optLong("decodeTokens", 0) ?: 0,
            decodeMs = stats?.optLong("decodeMs", 0) ?: 0,
            uncachedInputTokens = usage?.optLong("uncachedInputTokens", 0) ?: 0,
            outputTokens = usage?.optLong("outputTokens", 0) ?: 0,
            cacheReadTokens = usage?.optLong("cacheReadTokens", 0) ?: 0,
            pressureTokens = pressure?.optLong("pressureTokens", 0) ?: 0,
            contextWindow = pressure?.optLong("contextWindow", 0) ?: 0,
            permission = (values.optJSONObject("permissions")?.opt("currentValue") as? String),
            selectedModelProvider = selectedModel?.optString("provider")?.takeIf { it.isNotBlank() },
            selectedModelId = selectedModel?.optString("model")?.takeIf { it.isNotBlank() },
            goalId = goal?.optString("id")?.takeIf { it.isNotBlank() },
            goalRevision = goal?.optInt("revision", 0) ?: 0,
            goalPhase = goal?.optString("phase")?.takeIf { it.isNotBlank() },
            goalMaxRounds = goal?.optInt("maxGoalRounds", 0) ?: 0,
            goalRoundsStarted = rawGoal?.optInt("roundsStarted", 0) ?: 0,
        )
    }

    /**
     * `session/page` — one message-aligned history page (default = latest page).
     * Pass the returned cursor as [beforeSeq] to load the earlier page.
     */
    suspend fun sessionPage(sessionId: String, beforeSeq: Long? = null): DshHistoryPage = withContext(Dispatchers.IO) {
        val request = JSONObject()
            .put("address", JSONObject().put("kind", "session").put("sessionId", sessionId))
        if (beforeSeq != null) request.put("beforeSeq", beforeSeq)
        val value = rpc("session/page", JSONObject().put("request", request))
        val array = value.optJSONArray("records") ?: JSONArray()
        val records = buildList {
            for (i in 0 until array.length()) {
                val event = array.optJSONObject(i)?.optJSONObject("event") ?: continue
                add(
                    DshHistoryRecord(
                        seq = event.optLong("seq"),
                        time = event.optLong("time"),
                        type = event.optString("type"),
                        data = event.optJSONObject("data") ?: JSONObject(),
                    ),
                )
            }
        }
        DshHistoryPage(
            cursor = value.optLong("cursor"),
            hasMore = value.optBoolean("hasMore", false),
            records = records,
        )
    }

    /** Admit a real user prompt to a session (`session/prompt`, queue mode). */
    suspend fun sessionPrompt(
        sessionId: String,
        text: String,
        attachmentReceiptIds: List<String> = emptyList(),
        inlineImages: List<DshInlineImage> = emptyList(),
    ): Boolean = withContext(Dispatchers.IO) {
        val content = JSONArray()
        if (text.isNotBlank()) content.put(JSONObject().put("type", "text").put("text", text))
        for (receiptId in attachmentReceiptIds) {
            content.put(JSONObject().put("type", "file").put("receiptId", receiptId))
        }
        for (image in inlineImages) {
            val part = JSONObject().put("type", "image").put("mediaType", image.mediaType).put("data", image.data)
            if (image.name.isNotBlank()) part.put("name", image.name)
            content.put(part)
        }
        val request = JSONObject()
            .put("requestId", UUID.randomUUID().toString())
            .put("sessionId", sessionId)
            .put("mode", "queue")
            .put("content", content)
            .put("clientTimeZone", java.util.TimeZone.getDefault().id)
        val value = rpc("session/prompt", JSONObject().put("request", request))
        value.optBoolean("accepted", false)
    }

    /**
     * Execute a Host slash command for an existing session (`commands/execute`).
     * Used by the current-session permission picker with `/permission <preset>`.
     */
    suspend fun sessionCommand(sessionId: String, line: String): String = withContext(Dispatchers.IO) {
        val value = rpc(
            "commands/execute",
            JSONObject()
                .put("agentId", sessionId)
                .put("line", line)
                .put("submittedAttachments", JSONArray()),
        )
        val result = value.optJSONObject("result") ?: throw IOException("command result missing")
        val kind = result.optString("kind", "")
        val text = result.optString("text", "")
        if (kind != "success") throw IOException(text.ifBlank { "command failed" })
        text
    }

    /** `fileUploads/upload` — stage canonical base64 bytes (`request.data` + optional `request.name`). */
    suspend fun fileUploadBase64(agentId: String, base64: String, name: String): DshUploadReceipt =
        withContext(Dispatchers.IO) {
            val request = JSONObject().put("data", base64).put("name", name)
            val value = rpc(
                "fileUploads/upload",
                JSONObject().put("agentId", agentId).put("request", request),
            )
            val file = value.optJSONObject("file")
            DshUploadReceipt(
                receiptId = value.optString("receiptId", ""),
                name = file?.optString("name").orEmpty().ifBlank { name },
                bytes = file?.optLong("bytes", 0L) ?: 0L,
                attachmentId = file?.optString("attachmentId").orEmpty(),
            )
        }

    /**
     * Creates (or reuses) an ordinary blank Session. A cwd is used when no
     * workspace id is available; the Host still owns the final identity.
     */
    suspend fun sessionCreate(cwd: String? = null, agentPreset: String? = null): String = withContext(Dispatchers.IO) {
        val request = JSONObject()
        if (!cwd.isNullOrBlank()) request.put("cwd", cwd)
        if (!agentPreset.isNullOrBlank()) request.put("agentPreset", agentPreset)
        val value = rpc("session/create", JSONObject().put("request", request))
        val sessionId = value.optString("sessionId", "")
        if (sessionId.isBlank()) throw IllegalStateException("session/create returned no sessionId")
        sessionId
    }

    /** Fork the latest completed-turn prefix of a session into a new session. */
    suspend fun sessionFork(sessionId: String, atSeq: Long? = null): String = withContext(Dispatchers.IO) {
        val request = JSONObject().put("sessionId", sessionId)
        if (atSeq != null) request.put("atSeq", atSeq)
        val value = rpc("session/fork", JSONObject().put("request", request))
        value.optString("sessionId", "").ifBlank { error("session/fork returned no sessionId") }
    }

    /** Ask the Host to cancel the Session's active Agent turn. */
    suspend fun sessionCancel(sessionId: String): Boolean = withContext(Dispatchers.IO) {
        val value = rpc(
            "session/cancel",
            JSONObject().put("request", JSONObject().put("sessionId", sessionId)),
        )
        value.optBoolean("accepted", false)
    }

    /** Read the durable bytes behind an `image` tool-result content part. */
    suspend fun sessionReadAttachment(sessionId: String, ref: DshImageAttachment): ByteArray =
        withContext(Dispatchers.IO) {
            val attachment = JSONObject()
                .put("attachmentId", ref.attachmentId)
                .put("mediaType", ref.mediaType)
                .put("bytes", ref.bytes)
                .put("width", ref.width)
                .put("height", ref.height)
            if (ref.name.isNotBlank()) attachment.put("name", ref.name)
            val value = rpc(
                "session/attachment",
                JSONObject().put(
                    "request",
                    JSONObject().put("sessionId", sessionId).put("attachment", attachment),
                ),
            )
            val encoded = value.optString("data", "")
            if (encoded.isBlank()) throw IOException("session/attachment returned no data")
            Base64.decode(encoded, Base64.DEFAULT)
        }

    private suspend fun rpc(method: String, args: JSONObject, readTimeoutMs: Int = 15_000): JSONObject {
        val result = rpcResult(method, args, readTimeoutMs)
        if (!result.optBoolean("ok", false)) {
            throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
        }
        return result.optJSONObject("value") ?: JSONObject()
    }

    /** Same as rpc, but returns the whole `result` object so array-valued results can be read. */
    private suspend fun rpcResult(method: String, args: JSONObject, readTimeoutMs: Int = 15_000): JSONObject {
        val endpoint = URL(connection.baseUrl.trimEnd('/') + "/api/" + method)
        val conn = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8_000
            readTimeout = readTimeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Cookie", connection.cookie)
        }
        val cancelWatcher = watchHttpCancellation(currentCoroutineContext()[kotlinx.coroutines.Job]) { conn.disconnect() }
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
            return result
        } catch (t: Throwable) {
            currentCoroutineContext().ensureActive()
            throw t
        } finally {
            cancelWatcher?.cancel()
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

    /** Read the Host model catalog and flatten provider groups into selectable rows. */
    suspend fun modelsCatalog(): List<DshModelOption> = withContext(Dispatchers.IO) {
        val value = rpc("models/catalog", JSONObject())
        val groups = value.optJSONArray("groups") ?: JSONArray()
        val out = mutableListOf<DshModelOption>()
        for (i in 0 until groups.length()) {
            val group = groups.optJSONObject(i) ?: continue
            val provider = group.optString("id", "")
            val providerName = group.optString("name", provider).ifBlank { provider }
            val models = group.optJSONArray("models") ?: continue
            for (j in 0 until models.length()) {
                val model = models.optJSONObject(j) ?: continue
                val modelId = model.optString("id", "")
                if (modelId.isBlank()) continue
                val displayName = model.optString("name", modelId).ifBlank { modelId }
                out += DshModelOption(provider, providerName, modelId, displayName)
            }
        }
        out
    }

    /** Select a Session-local provider/model pair (and optional reasoning effort). */
    suspend fun sessionSelectModel(
        sessionId: String,
        provider: String,
        model: String,
        reasoningEffort: String? = null,
    ) = withContext(Dispatchers.IO) {
        val request = JSONObject()
            .put("sessionId", sessionId)
            .put("provider", provider)
            .put("model", model)
        if (!reasoningEffort.isNullOrBlank()) request.put("reasoningEffort", reasoningEffort)
        rpc("session/selectModel", JSONObject().put("request", request))
        Unit
    }

    private fun goalRef(goalId: String, revision: Int): JSONObject =
        JSONObject().put("id", goalId).put("revision", revision)

    suspend fun goalsEdit(
        agentId: String,
        goalId: String,
        revision: Int,
        objective: String,
        maxGoalRounds: Int? = null,
    ) = withContext(Dispatchers.IO) {
            val request = JSONObject().put("objective", objective)
            if (maxGoalRounds != null) request.put("maxGoalRounds", maxGoalRounds)
            rpc(
                "goals/edit",
                JSONObject()
                    .put("agentId", agentId)
                    .put("ref", goalRef(goalId, revision))
                    .put("request", request),
            )
        }

    suspend fun goalsClear(agentId: String, goalId: String, revision: Int) =
        withContext(Dispatchers.IO) {
            rpc(
                "goals/clear",
                JSONObject().put("agentId", agentId).put("ref", goalRef(goalId, revision)),
            )
        }

    suspend fun goalsResume(agentId: String, goalId: String, revision: Int) =
        withContext(Dispatchers.IO) {
            rpc(
                "goals/resume",
                JSONObject().put("agentId", agentId).put("ref", goalRef(goalId, revision)),
            )
        }

    suspend fun goalsPause(agentId: String, goalId: String, revision: Int) =
        withContext(Dispatchers.IO) {
            rpc(
                "goals/pause",
                JSONObject().put("agentId", agentId).put("ref", goalRef(goalId, revision)),
            )
        }

    /** `goals/get` — live GoalView including the process-local activation (`armed` / `disarmed`). */
    suspend fun goalGet(agentId: String): DshGoalView? = withContext(Dispatchers.IO) {
        parseGoalView(rpc("goals/get", JSONObject().put("agentId", agentId)))
    }

    /** Register an existing host directory as a Workspace (idempotent by path). */
    suspend fun workspaceCreate(path: String): String = withContext(Dispatchers.IO) {
        val value = rpc(
            "workspace/create",
            JSONObject().put("request", JSONObject().put("path", path)),
        )
        val workspace = value.optJSONObject("workspace")
        workspace?.optString("title", "")?.ifBlank { workspace.optString("path", "") }.orEmpty()
    }

    /** Rename a registered Workspace; returns its accepted title. */
    suspend fun workspaceRename(workspaceId: String, title: String): String = withContext(Dispatchers.IO) {
        val value = rpc(
            "workspace/rename",
            JSONObject().put("request", JSONObject().put("workspaceId", workspaceId).put("title", title)),
        )
        value.optJSONObject("workspace")?.optString("title", "")?.ifBlank { title } ?: title
    }

    /**
     * Move a Workspace within the durable registry order. A null
     * [beforeWorkspaceId] appends it at the end (Host `insertBefore` semantics);
     * returns the complete resulting workspaceIds order.
     */
    suspend fun workspaceInsertBefore(workspaceId: String, beforeWorkspaceId: String?): List<String> =
        withContext(Dispatchers.IO) {
            val request = JSONObject().put("workspaceId", workspaceId)
            if (beforeWorkspaceId != null) request.put("beforeWorkspaceId", beforeWorkspaceId)
            val value = rpc("workspace/insertBefore", JSONObject().put("request", request))
            stringArray(value, "workspaceIds")
        }

    /** Remove a Workspace from the registry (its folder and sessions stay). */
    suspend fun workspaceDelete(workspaceId: String): Boolean = withContext(Dispatchers.IO) {
        val value = rpc(
            "workspace/delete",
            JSONObject().put("request", JSONObject().put("workspaceId", workspaceId)),
        )
        value.optBoolean("deleted", true)
    }

    private fun stringArray(value: JSONObject, key: String): List<String> {
        val arr = value.optJSONArray(key) ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i, "")
                if (s.isNotBlank()) add(s)
            }
        }
    }

    /** Pin a Session to the sidebar; returns the new pinnedSessionIds order (newest first). */
    suspend fun workspacePinSession(sessionId: String): List<String> = withContext(Dispatchers.IO) {
        val value = rpc(
            "workspace/pinSession",
            JSONObject().put("request", JSONObject().put("sessionId", sessionId)),
        )
        stringArray(value, "pinnedSessionIds")
    }

    suspend fun workspaceUnpinSession(sessionId: String): List<String> = withContext(Dispatchers.IO) {
        val value = rpc(
            "workspace/unpinSession",
            JSONObject().put("request", JSONObject().put("sessionId", sessionId)),
        )
        stringArray(value, "pinnedSessionIds")
    }

    /** Archive a Session; with [stopActivity] the Host first stops its running turn/subagents/jobs. */
    suspend fun workspaceArchiveSession(sessionId: String, stopActivity: Boolean = false): List<String> =
        withContext(Dispatchers.IO) {
            val request = JSONObject().put("sessionId", sessionId)
            if (stopActivity) request.put("stopActivity", true)
            val value = rpc("workspace/archiveSession", JSONObject().put("request", request))
            stringArray(value, "archivedSessionIds")
        }

    suspend fun workspaceUnarchiveSession(sessionId: String): List<String> = withContext(Dispatchers.IO) {
        val value = rpc(
            "workspace/unarchiveSession",
            JSONObject().put("request", JSONObject().put("sessionId", sessionId)),
        )
        stringArray(value, "archivedSessionIds")
    }

    /**
     * List direct workspace children. The gateway's workspaceFiles scope id is
     * resolved from the Session id on this Host (`workspaceFileScopeId`).
     */
    suspend fun workspaceFilesList(scopeId: String, path: String): List<DshWorkspaceEntry> =
        withContext(Dispatchers.IO) {
            val args = JSONObject()
                .put("workspaceFileScopeId", scopeId)
                .put("path", path)
            val value = rpc("workspaceFiles/list", args)
            val entries = value.optJSONArray("entries") ?: JSONArray()
            val out = mutableListOf<DshWorkspaceEntry>()
            for (i in 0 until entries.length()) {
                val e = entries.optJSONObject(i) ?: continue
                val name = e.optString("name", "")
                if (name.isBlank()) continue
                out += DshWorkspaceEntry(
                    name = name,
                    type = e.optString("type", "file"),
                    size = if (e.has("size")) e.optLong("size") else null,
                )
            }
            out
        }

    /** Read the first page of a UTF-8 text file from the Session workspace. */
    suspend fun workspaceFilesRead(
        scopeId: String,
        path: String,
        offset: Int = 1,
        limit: Int? = null,
    ): DshWorkspaceFileText = withContext(Dispatchers.IO) {
        val range = JSONObject().put("offset", offset)
        if (limit != null) range.put("limit", limit)
        val args = JSONObject()
            .put("workspaceFileScopeId", scopeId)
            .put("path", path)
            .put("range", range)
        val value = rpc("workspaceFiles/read", args)
        DshWorkspaceFileText(
            text = value.optString("text", ""),
            lines = value.optInt("lines", 0),
            eof = value.optBoolean("eof", true),
            offset = value.optInt("offset", offset),
            bytes = if (value.has("bytes")) value.optLong("bytes") else null,
        )
    }

    /**
     * `workspaceFiles/readBytes` — raw file bytes. The Host replies with a
     * multipart body: a `bytes-0` form part holds the bytes and a `metadata`
     * part holds the ordinary server-response envelope.
     */
    suspend fun workspaceFilesReadBytes(
        scopeId: String,
        path: String,
        maxBytes: Int? = null,
    ): DshWorkspaceFileBytes = withContext(Dispatchers.IO) {
        val options = JSONObject()
        if (maxBytes != null) options.put("range", JSONObject().put("length", maxBytes))
        val args = JSONObject()
            .put("workspaceFileScopeId", scopeId)
            .put("path", path)
            .put("options", options)
        val endpoint = URL(connection.baseUrl.trimEnd('/') + "/api/workspaceFiles/readBytes")
        val conn = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8_000
            readTimeout = 30_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json, multipart/form-data")
            setRequestProperty("Cookie", connection.cookie)
        }
        try {
            val request = JSONObject()
                .put("type", "client-request")
                .put("rpcId", UUID.randomUUID().toString())
                .put("method", "workspaceFiles/readBytes")
                .put("payload", JSONObject().put("args", args))
            conn.outputStream.use { it.write(request.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val raw = stream?.use { it.readBytes() } ?: ByteArray(0)
            if (code !in 200..299) {
                throw IOException("HTTP $code: ${String(raw, Charsets.UTF_8).take(200)}")
            }
            val contentType = conn.contentType ?: ""
            val envelopeText: String
            var bytes: ByteArray? = null
            if (contentType.startsWith("multipart/")) {
                val parsed = parseReadBytesMultipart(contentType, raw)
                    ?: throw IOException("workspaceFiles/readBytes: 无法解析 multipart 响应")
                envelopeText = parsed.metadataJson
                    ?: throw IOException("workspaceFiles/readBytes: 缺少 metadata")
                bytes = parsed.bytes
            } else {
                envelopeText = String(raw, Charsets.UTF_8)
            }
            val envelope = JSONObject(envelopeText)
            val result = envelope.optJSONObject("result")
                ?: throw IOException("DSH response missing result")
            if (!result.optBoolean("ok", false)) {
                throw IOException("DSH error: ${result.opt("error") ?: result.toString().take(200)}")
            }
            val value = result.optJSONObject("value") ?: JSONObject()
            DshWorkspaceFileBytes(
                data = bytes ?: ByteArray(0),
                eof = value.optBoolean("eof", true),
                offset = value.optInt("offset", 0),
                absolutePath = value.optString("absolutePath").takeIf { it.isNotBlank() },
                totalBytes = if (value.has("bytes")) value.optLong("bytes") else null,
            )
        } finally {
            conn.disconnect()
        }
    }

    suspend fun workspaceFilesSearch(scopeId: String, query: String): DshWorkspaceSearchResult =
        withContext(Dispatchers.IO) {
            val request = JSONObject()
                .put("query", query)
                .put("excludedPaths", JSONArray())
                .put("includeHidden", false)
                .put("respectGitignore", true)
            val args = JSONObject()
                .put("workspaceFileScopeId", scopeId)
                .put("request", request)
            val value = rpc("workspaceFiles/search", args)
            val arr = value.optJSONArray("matches") ?: JSONArray()
            val out = mutableListOf<DshWorkspaceSearchMatch>()
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i) ?: continue
                val path = m.optString("path", "")
                if (path.isBlank()) continue
                out += DshWorkspaceSearchMatch(path, m.optString("type", "file"))
            }
            DshWorkspaceSearchResult(
                matches = out,
                truncated = value.optBoolean("truncated", false),
                incomplete = value.optBoolean("incomplete", false),
            )
        }

    suspend fun terminalList(sessionId: String): List<DshTerminalInfo> =
        withContext(Dispatchers.IO) {
            val result = rpcResult("terminal/list", JSONObject().put("sessionId", sessionId))
            if (!result.optBoolean("ok", false)) {
                throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
            }
            val arr = result.opt("value") as? JSONArray
            val out = mutableListOf<DshTerminalInfo>()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val t = arr.optJSONObject(i) ?: continue
                    parseTerminalInfo(t)?.let { out += it }
                }
            }
            out
        }

    /** `fileReferences/list` — path candidates for the `@` mention picker (query is the text after `@`). */
    suspend fun fileReferencesList(agentId: String, query: String): List<DshFileReference> =
        withContext(Dispatchers.IO) {
            val result = rpcResult(
                "fileReferences/list",
                JSONObject().put("agentId", agentId).put("query", query),
            )
            if (!result.optBoolean("ok", false)) {
                throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
            }
            val arr = result.opt("value") as? JSONArray
            val out = mutableListOf<DshFileReference>()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val path = o.optString("path", "")
                    if (path.isNotBlank()) out += DshFileReference(path, o.optString("kind", "file"))
                }
            }
            out
        }

    /** `sessionReferenceResolver/candidates` — `@[...](dsh-session:…)` mentions for the picker. */
    suspend fun sessionMentionCandidates(agentId: String, query: String): List<DshSessionMention> =
        withContext(Dispatchers.IO) {
            val result = rpcResult(
                "sessionReferenceResolver/candidates",
                JSONObject().put("agentId", agentId).put("query", query),
            )
            if (!result.optBoolean("ok", false)) {
                throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
            }
            val arr = result.opt("value") as? JSONArray
            val out = mutableListOf<DshSessionMention>()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val mention = o.optString("mention", "")
                    if (mention.isBlank()) continue
                    out += DshSessionMention(
                        sessionId = o.optString("sessionId", ""),
                        label = o.optString("label", ""),
                        displayTitle = o.optString("displayTitle", ""),
                        mention = mention,
                    )
                }
            }
            out
        }

    /** `commands/list` — slash commands available to the current session/agent. */
    suspend fun commandsList(agentId: String): List<DshSlashCommand> = withContext(Dispatchers.IO) {
        val result = rpcResult("commands/list", JSONObject().put("agentId", agentId))
        if (!result.optBoolean("ok", false)) {
            throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
        }
        val arr = result.opt("value") as? JSONArray
        val out = mutableListOf<DshSlashCommand>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("name", "")
                if (name.isBlank()) continue
                out += DshSlashCommand(
                    name = name,
                    description = o.optString("description", ""),
                    hint = o.optJSONObject("input")?.optString("hint", "").orEmpty(),
                )
            }
        }
        out
    }

    /** `commands/execute` — parse and run a slash command without sending it to the model. Null when the line doesn't resolve. */
    suspend fun commandsExecute(
        agentId: String,
        line: String,
        attachmentReceiptIds: List<String> = emptyList(),
        inlineImages: List<DshInlineImage> = emptyList(),
    ): DshCommandOutcome? = withContext(Dispatchers.IO) {
        val attachments = JSONArray()
        for (receiptId in attachmentReceiptIds) {
            attachments.put(JSONObject().put("type", "file").put("receiptId", receiptId))
        }
        for (image in inlineImages) {
            val part = JSONObject().put("type", "image").put("mediaType", image.mediaType).put("data", image.data)
            if (image.name.isNotBlank()) part.put("name", image.name)
            attachments.put(part)
        }
        val result = rpcResult(
            "commands/execute",
            JSONObject().put("agentId", agentId).put("line", line).put("submittedAttachments", attachments),
        )
        if (!result.optBoolean("ok", false)) {
            throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
        }
        val value = result.opt("value")
        if (value === null || value === JSONObject.NULL) return@withContext null
        val obj = value as? JSONObject ?: return@withContext null
        val outcome = obj.optJSONObject("result")
        DshCommandOutcome(
            commandId = obj.optString("commandId", ""),
            kind = outcome?.optString("kind").orEmpty(),
            text = outcome?.optString("text").orEmpty(),
        )
    }

    /** `pluginInventory/list` — current-profile plugin inventory (239 entries on the reference host). */
    suspend fun pluginInventoryList(): DshPluginInventory = withContext(Dispatchers.IO) {
        val result = rpcResult("pluginInventory/list", JSONObject())
        if (!result.optBoolean("ok", false)) {
            throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
        }
        val value = result.optJSONObject("value") ?: JSONObject()
        val arr = value.optJSONArray("entries") ?: JSONArray()
        val entries = mutableListOf<DshPluginInfo>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val meta = o.optJSONObject("meta")
            entries += DshPluginInfo(
                entryId = o.optString("entryId", ""),
                moduleName = o.optString("moduleName", ""),
                enabled = o.optBoolean("enabled", false),
                fiberPhase = if (o.isNull("fiberPhase")) null else o.optString("fiberPhase"),
                title = localizedMetaText(meta?.opt("title")).ifBlank { o.optString("entryId", "") },
                description = localizedMetaText(meta?.opt("description")).ifBlank { o.optString("moduleName", "") },
                readOnlyReason = if (o.isNull("readOnlyReason")) null else o.optString("readOnlyReason").takeIf { it.isNotBlank() },
            )
        }
        DshPluginInventory(
            entries = entries,
            agentPresets = value.optInt("agentPresets", 0),
            managementAvailable = value.optBoolean("managementAvailable", false),
        )
    }

    /** `pluginManager/setPluginEnabled` — persist a plugin entry's desired enablement. */
    suspend fun pluginSetEnabled(id: String, enabled: Boolean): DshPluginToggleResult = withContext(Dispatchers.IO) {
        val result = rpcResult(
            "pluginManager/setPluginEnabled",
            JSONObject().put("id", id).put("enabled", enabled),
        )
        if (!result.optBoolean("ok", false)) {
            throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
        }
        val value = result.optJSONObject("value") ?: JSONObject()
        DshPluginToggleResult(
            enabled = value.optBoolean("enabled", enabled),
            changed = value.optBoolean("changed", false),
            application = value.optString("application", ""),
            warningCount = value.optJSONArray("warnings")?.length() ?: 0,
        )
    }

    /** `pluginManager/setBundleEnabled` — select or remove a bundle layer (name = package name). */
    suspend fun pluginSetBundleEnabled(name: String, enabled: Boolean): DshPluginToggleResult =
        withContext(Dispatchers.IO) {
            val result = rpcResult(
                "pluginManager/setBundleEnabled",
                JSONObject().put("name", name).put("enabled", enabled),
            )
            if (!result.optBoolean("ok", false)) {
                throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
            }
            val value = result.optJSONObject("value") ?: JSONObject()
            DshPluginToggleResult(
                enabled = value.optBoolean("enabled", enabled),
                changed = value.optBoolean("changed", false),
                application = value.optString("application", ""),
                warningCount = value.optJSONArray("warnings")?.length() ?: 0,
            )
        }

    /** `pluginManager/installBundle` — install one package spec into the current profile (pnpm). */
    suspend fun pluginInstallBundle(
        spec: String,
        enabled: Boolean = true,
        saveExact: Boolean = false,
        registry: String? = null,
        approvedBuilds: List<String> = emptyList(),
    ): JSONObject = withContext(Dispatchers.IO) {
        val options = JSONObject().put("enabled", enabled).put("saveExact", saveExact)
        if (!registry.isNullOrBlank()) options.put("registry", registry.trim())
        if (approvedBuilds.isNotEmpty()) options.put("approvedBuilds", JSONArray(approvedBuilds))
        rpc(
            "pluginManager/installBundle",
            JSONObject().put("spec", spec).put("options", options),
            readTimeoutMs = 60_000,
        )
    }

    /** `pluginManager/removeBundle` — unload/remove a profile-owned bundle dependency. */
    suspend fun pluginRemoveBundle(name: String): JSONObject = withContext(Dispatchers.IO) {
        rpc("pluginManager/removeBundle", JSONObject().put("name", name), readTimeoutMs = 60_000)
    }

    /** `pluginManager/listBundles` — bundles/patch layers available for the current profile. */
    suspend fun pluginListBundles(): List<DshPluginBundle> = withContext(Dispatchers.IO) {
        val result = rpcResult("pluginManager/listBundles", JSONObject())
        if (!result.optBoolean("ok", false)) {
            throw IOException("DSH error: ${result.opt("error")?.toString() ?: result.toString().take(200)}")
        }
        val arr = result.optJSONArray("value") ?: JSONArray()
        val out = mutableListOf<DshPluginBundle>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val meta = o.optJSONObject("meta")
            out += DshPluginBundle(
                name = o.optString("name", ""),
                version = if (o.isNull("version")) "" else o.optString("version", ""),
                enabled = o.optBoolean("enabled", false),
                installed = o.optBoolean("installed", false),
                optional = o.optBoolean("optional", false),
                removable = o.optBoolean("removable", false),
                description = localizedMetaText(meta?.opt("description"))
                    .ifBlank { o.optString("description", "") },
            )
        }
        out
    }

    suspend fun terminalCreate(agentId: String, id: String, cols: Int = 80, rows: Int = 24): DshTerminalInfo =
        withContext(Dispatchers.IO) {
            val args = JSONObject().put("agentId", agentId).put(
                "request",
                JSONObject().put("id", id).put("cols", cols).put("rows", rows),
            )
            val value = rpc("terminal/create", args)
            parseTerminalInfo(value) ?: error("terminal/create 返回缺少 id")
        }

    suspend fun deepseekImportLimits(): DshDeepseekImportLimits = withContext(Dispatchers.IO) {
        val v = rpc("deepseekChatImport/limits", JSONObject())
        DshDeepseekImportLimits(
            maxUploadBytes = v.optLong("maxUploadBytes", 0L),
            maxSessions = v.optInt("maxSessions", 0),
            account = v.optBoolean("account", false),
        )
    }

    /**
     * POST a DeepSeek export ZIP to the Host owner-only import route and read
     * its NDJSON progress/outcome stream. [input] remains owned by the caller.
     */
    suspend fun deepseekImportArchive(
        workspaceId: String,
        input: InputStream,
        contentLength: Long,
        onUpload: (sent: Long, total: Long) -> Unit = { _, _ -> },
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): DshDeepseekImportOutcome = withContext(Dispatchers.IO) {
        val endpoint = URL(
            connection.baseUrl.trimEnd('/') +
                "/api/deepseek-chat-import/archive?workspaceId=" +
                URLEncoder.encode(workspaceId, "UTF-8"),
        )
        val conn = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 600_000
            doOutput = true
            setRequestProperty("Content-Type", "application/octet-stream")
            setRequestProperty("Accept", "application/x-ndjson")
            setRequestProperty("Cookie", connection.cookie)
            if (contentLength >= 0) setFixedLengthStreamingMode(contentLength) else setChunkedStreamingMode(65_536)
        }
        val cancelWatcher = watchHttpCancellation(currentCoroutineContext()[kotlinx.coroutines.Job]) { conn.disconnect() }
        try {
            conn.outputStream.use { out ->
                val buffer = ByteArray(65_536)
                var sent = 0L
                var lastReported = -1L
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val n = input.read(buffer)
                    if (n < 0) break
                    if (n > 0) {
                        out.write(buffer, 0, n)
                        sent += n
                        if (shouldReportUploadProgress(sent, lastReported, contentLength, n)) {
                            lastReported = sent
                            withContext(Dispatchers.Main) { onUpload(sent, contentLength) }
                        }
                    }
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            if (code !in 200..299) {
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                throw IOException("导入请求失败 HTTP $code: ${text.take(300)}")
            }
            var outcome: JSONObject? = null
            stream?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val line = reader.readLine() ?: break
                    if (line.isBlank()) continue
                    val frame = JSONObject(line)
                    when (frame.optString("type")) {
                        "progress" -> {
                            val done = frame.optInt("done")
                            val total = frame.optInt("total")
                            withContext(Dispatchers.Main) { onProgress(done, total) }
                        }
                        "outcome" -> outcome = frame.optJSONObject("outcome")
                    }
                }
            }
            val raw = outcome ?: throw IOException("导入被中断：未收到 outcome")
            if (!raw.optBoolean("ok", false)) {
                val err = raw.optJSONObject("error")
                val reason = err?.optString("reason").orEmpty()
                val message = err?.optString("message").orEmpty().ifBlank { reason.ifBlank { "导入失败" } }
                return@withContext DshDeepseekImportOutcome(
                    ok = false,
                    errorMessage = message,
                    errorReason = reason.ifBlank { null },
                )
            }
            val value = raw.optJSONObject("value") ?: JSONObject()
            val ids = mutableListOf<String>()
            val arr = value.optJSONArray("sessionIds")
            if (arr != null) for (i in 0 until arr.length()) ids += arr.optString(i)
            DshDeepseekImportOutcome(
                ok = true,
                sessionIds = ids,
                conversationCount = value.optInt("conversationCount", 0),
                omittedByLimit = value.optInt("omittedByLimit", 0),
                skippedCount = value.optJSONArray("skipped")?.length() ?: 0,
                workspacePath = value.optString("workspacePath").takeIf { it.isNotBlank() },
            )
        } catch (t: Throwable) {
            // A cancel closes the connection; prefer the cancellation signal
            // over the resulting socket/stream IOException in the UI.
            currentCoroutineContext().ensureActive()
            throw t
        } finally {
            cancelWatcher?.cancel()
            conn.disconnect()
        }
    }

    /**
     * Ask the Host's DeepSeek account service to export the signed-in
     * account's chat history and import it through the same NDJSON protocol.
     */
    suspend fun deepseekImportAccount(
        workspaceId: String,
        onExportState: (String) -> Unit = {},
        onDownload: (received: Long, total: Long?) -> Unit = { _, _ -> },
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): DshDeepseekImportOutcome = withContext(Dispatchers.IO) {
        val endpoint = URL(connection.baseUrl.trimEnd('/') + "/api/deepseek-chat-import/account")
        val payload = JSONObject()
            .put("workspaceId", workspaceId)
            .put(
                "client",
                JSONObject()
                    .put("version", dev.dsh.webnative.BuildConfig.VERSION_NAME)
                    .put("locale", java.util.Locale.getDefault().toLanguageTag())
                    .put(
                        "timezoneOffsetSeconds",
                        java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 1000,
                    ),
            )
        val conn = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 600_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/x-ndjson")
            setRequestProperty("Cookie", connection.cookie)
        }
        val cancelWatcher = watchHttpCancellation(currentCoroutineContext()[kotlinx.coroutines.Job]) { conn.disconnect() }
        try {
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            if (code !in 200..299) {
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                throw IOException("账号导入请求失败 HTTP $code: ${text.take(300)}")
            }
            var outcome: JSONObject? = null
            stream?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val line = reader.readLine() ?: break
                    if (line.isBlank()) continue
                    val frame = JSONObject(line)
                    when (frame.optString("type")) {
                        "export" -> {
                            val exportState = frame.optString("state")
                            withContext(Dispatchers.Main) { onExportState(exportState) }
                        }
                        "download" -> {
                            val received = frame.optLong("received", 0L)
                            val total = if (frame.has("total") && !frame.isNull("total")) {
                                frame.optLong("total", -1L).takeIf { it >= 0 }
                            } else null
                            withContext(Dispatchers.Main) { onDownload(received, total) }
                        }
                        "progress" -> {
                            val done = frame.optInt("done")
                            val total = frame.optInt("total")
                            withContext(Dispatchers.Main) { onProgress(done, total) }
                        }
                        "outcome" -> outcome = frame.optJSONObject("outcome")
                    }
                }
            }
            val raw = outcome ?: throw IOException("账号导入被中断：未收到 outcome")
            if (!raw.optBoolean("ok", false)) {
                val err = raw.optJSONObject("error")
                val reason = err?.optString("reason").orEmpty()
                val message = err?.optString("message").orEmpty().ifBlank { reason.ifBlank { "账号导入失败" } }
                return@withContext DshDeepseekImportOutcome(
                    ok = false,
                    errorMessage = message,
                    errorReason = reason.ifBlank { null },
                )
            }
            val value = raw.optJSONObject("value") ?: JSONObject()
            val ids = mutableListOf<String>()
            val arr = value.optJSONArray("sessionIds")
            if (arr != null) for (i in 0 until arr.length()) ids += arr.optString(i)
            DshDeepseekImportOutcome(
                ok = true,
                sessionIds = ids,
                conversationCount = value.optInt("conversationCount", 0),
                omittedByLimit = value.optInt("omittedByLimit", 0),
                skippedCount = value.optJSONArray("skipped")?.length() ?: 0,
                workspacePath = value.optString("workspacePath").takeIf { it.isNotBlank() },
            )
        } catch (t: Throwable) {
            currentCoroutineContext().ensureActive()
            throw t
        } finally {
            cancelWatcher?.cancel()
            conn.disconnect()
        }
    }

    suspend fun terminalClose(agentId: String, id: String) =
        withContext(Dispatchers.IO) {
            rpc("terminal/close", JSONObject().put("agentId", agentId).put("id", id))
        }

    suspend fun sessionSearch(query: String): DshSessionSearchResult =
        withContext(Dispatchers.IO) {
            val args = JSONObject().put("request", JSONObject().put("query", query))
            val value = rpc("session/search", args)
            val arr = value.optJSONArray("items") ?: JSONArray()
            val out = mutableListOf<DshSessionSearchHit>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val sid = o.optString("sessionId", "")
                if (sid.isBlank()) continue
                out += DshSessionSearchHit(sid, o.optString("snippet", ""))
            }
            DshSessionSearchResult(out, value.optBoolean("hasMore", false))
        }

    suspend fun sessionRename(sessionId: String, title: String): String =
        withContext(Dispatchers.IO) {
            val args = JSONObject().put(
                "request",
                JSONObject().put("sessionId", sessionId).put("title", title),
            )
            val value = rpc("session/rename", args)
            value.optString("title", title).ifBlank { title }
        }

    /** `agentPresets/list` — roster rows (id/order/isDefault) for the new-task default. */
    suspend fun agentPresetsList(): List<DshAgentPresetRow> = withContext(Dispatchers.IO) {
        val value = rpc("agentPresets/list", JSONObject())
        val arr = value.optJSONArray("presets") ?: JSONArray()
        val out = mutableListOf<DshAgentPresetRow>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id", "")
            if (id.isBlank()) continue
            out += DshAgentPresetRow(id = id, order = o.optInt("order", 0), isDefault = o.optBoolean("isDefault", false))
        }
        out
    }

    /** `schedule/create` — returns the created task id. */
    suspend fun scheduleCreate(title: String, prompt: String, timing: JSONObject, target: JSONObject? = null): String =
        withContext(Dispatchers.IO) {
            val request = JSONObject()
                .put("title", title)
                .put("prompt", prompt)
                .put("timing", timing)
            if (target != null) request.put("target", target)
            val value = rpc("schedule/create", JSONObject().put("request", request))
            value.optString("id")
        }

    /** `schedule/edit` update action for title/prompt (timing unchanged). */
    suspend fun scheduleUpdate(id: String, title: String, prompt: String): JSONObject =
        withContext(Dispatchers.IO) {
            val patch = JSONObject().put("title", title).put("prompt", prompt)
            rpc(
                "schedule/edit",
                JSONObject().put(
                    "request",
                    JSONObject().put("id", id).put("action", "update").put("patch", patch),
                ),
            )
        }

    /** `schedule/run` — trigger one task now. */
    suspend fun scheduleRun(id: String): JSONObject = withContext(Dispatchers.IO) {
        rpc("schedule/run", JSONObject().put("request", JSONObject().put("id", id)))
    }

    /** `schedule/edit` delete action. */
    suspend fun scheduleDelete(id: String): Boolean = withContext(Dispatchers.IO) {
        val value = rpc(
            "schedule/edit",
            JSONObject().put("request", JSONObject().put("id", id).put("action", "delete")),
        )
        value.optBoolean("deleted", false)
    }

    /** `schedule/list` — real automation tasks (newest first from Host). */
    suspend fun scheduleList(): List<DshScheduleItem> = withContext(Dispatchers.IO) {
        val value = rpc("schedule/list", JSONObject().put("request", JSONObject()))
        val arr = value.optJSONArray("items") ?: JSONArray()
        val out = mutableListOf<DshScheduleItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id", "")
            if (id.isBlank()) continue
            val kind = o.optString("kind", "")
            val schedule = when (kind) {
                "every" -> {
                    val s = o.optLong("everySeconds", 0L)
                    when {
                        s >= 3600 && s % 3600 == 0L -> "每 ${s / 3600} 小时"
                        s >= 60 && s % 60 == 0L -> "每 ${s / 60} 分钟"
                        else -> "每 $s 秒"
                    }
                }
                "daily" -> {
                    val d = o.optJSONObject("daily") ?: o
                    val time = d.optString("time").removeSuffix(".000")
                    val tz = d.optString("timeZone").ifBlank { d.optString("time_zone") }
                    if (time.isNotBlank()) {
                        "每天 $time" + if (tz.isNotBlank()) " ($tz)" else ""
                    } else "每天"
                }
                "weekly" -> {
                    val w = o.optJSONObject("weekly") ?: o
                    val days = w.optJSONArray("weekdays")?.let { a ->
                        (0 until a.length()).joinToString(",") { a.optInt(it).toString() }
                    }.orEmpty()
                    val time = w.optString("time").removeSuffix(".000")
                    val tz = w.optString("timeZone").ifBlank { w.optString("time_zone") }
                    if (days.isNotBlank() || time.isNotBlank()) {
                        "每周 $days $time".trimEnd() + if (tz.isNotBlank()) " ($tz)" else ""
                    } else "每周"
                }
                "cron" -> {
                    val c = o.optJSONObject("cron") ?: o
                    val expr = c.optString("expression")
                    val tz = c.optString("timeZone").ifBlank { c.optString("time_zone") }
                    if (expr.isNotBlank()) {
                        "cron $expr" + if (tz.isNotBlank()) " ($tz)" else ""
                    } else "cron"
                }
                "rrule" -> o.optString("rrule")
                "after" -> "之后 ${o.optLong("afterSeconds")} 秒"
                "at" -> "一次性 ${o.optString("scheduledAt")}"
                else -> o.optString("scheduledAt")
            }
            out += DshScheduleItem(
                id = id,
                title = o.optString("title").ifBlank { o.optString("prompt").lineSequence().firstOrNull().orEmpty().take(60) },
                prompt = o.optString("prompt"),
                status = o.optString("status", "active"),
                kind = kind,
                schedule = schedule,
            )
        }
        out
    }

    /** `schedule/history` — newest-first saved deliveries for a task (limit 1..100, optional `before` cursor). */
    suspend fun scheduleHistory(id: String, limit: Int = 20, before: String? = null): DshScheduleHistory =
        withContext(Dispatchers.IO) {
            val request = JSONObject().put("id", id).put("limit", limit.coerceIn(1, 100))
            if (!before.isNullOrBlank()) request.put("before", before)
            val value = rpc("schedule/history", JSONObject().put("request", request))
            val arr = value.optJSONArray("records") ?: JSONArray()
            val out = mutableListOf<DshScheduleHistoryRecord>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out += DshScheduleHistoryRecord(
                    scheduledAt = o.optString("scheduledAt", ""),
                    deliveredAt = o.optString("deliveredAt", ""),
                    messageId = o.optString("messageId", ""),
                    targetSessionId = o.optString("targetSessionId", ""),
                    prompt = o.optString("prompt", ""),
                )
            }
            val retention = value.optJSONObject("retention")
            DshScheduleHistory(
                records = out,
                earlierRecordsUnavailable = value.optBoolean("earlierRecordsUnavailable", false),
                earlierRecordsPruned = value.optBoolean("earlierRecordsPruned", false),
                retentionDays = retention?.optInt("days", 0) ?: 0,
                retentionRecords = retention?.optInt("records", 0) ?: 0,
            )
        }

    /** `deviceHub/list` — devices visible on the Host plus the current device id. */
    suspend fun deviceHubList(): DshDeviceList = withContext(Dispatchers.IO) {
        val value = rpc("deviceHub/list", JSONObject())
        val arr = value.optJSONArray("devices") ?: JSONArray()
        val out = mutableListOf<DshDeviceInfo>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id", "")
            if (id.isBlank()) continue
            val states = o.optJSONArray("states")
            val statuses = mutableListOf<String>()
            if (states != null) {
                for (j in 0 until states.length()) {
                    val st = states.optJSONObject(j)?.optString("status") ?: continue
                    if (st.isNotBlank()) statuses += st
                }
            }
            out += DshDeviceInfo(
                id = id,
                kind = o.optString("kind", ""),
                model = o.optString("model", ""),
                platform = o.optString("platform", ""),
                platformVersion = o.optString("platformVersion", ""),
                browserName = o.optJSONObject("browser")?.optString("name").orEmpty(),
                statuses = statuses,
                lastLoginAt = o.optLong("lastLoginAt", 0L),
            )
        }
        DshDeviceList(value.optString("currentDeviceId", ""), out)
    }

    suspend fun settingsDescribe(): List<DshSettingsNamespace> =
        withContext(Dispatchers.IO) {
            val value = rpc("settings/describe", JSONObject())
            val arr = value.optJSONArray("namespaces") ?: JSONArray()
            val out = mutableListOf<DshSettingsNamespace>()
            for (i in 0 until arr.length()) {
                val ns = arr.optJSONObject(i) ?: continue
                val key = ns.optString("ns", "")
                if (key.isBlank()) continue
                out += DshSettingsNamespace(
                    ns = key,
                    value = ns.optJSONObject("value") ?: JSONObject(),
                    revision = ns.optInt("revision", 0),
                )
            }
            out
        }

    suspend fun settingsUpdate(ns: String, patch: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            rpc("settings/update", JSONObject().put("ns", ns).put("patch", patch))
        }

    suspend fun credentialsDescribe(refs: List<String>): Map<String, DshCredentialInfo> =
        withContext(Dispatchers.IO) {
            val args = JSONObject().put("refs", JSONArray(refs))
            val value = rpc("credentials/describe", args)
            val out = mutableMapOf<String, DshCredentialInfo>()
            val it = value.keys()
            while (it.hasNext()) {
                val ref = it.next()
                val o = value.optJSONObject(ref) ?: continue
                out[ref] = DshCredentialInfo(
                    configured = o.optBoolean("configured", false),
                    writable = o.optBoolean("writable", false),
                )
            }
            out
        }

    suspend fun credentialsSet(ref: String, value: String) {
        withContext(Dispatchers.IO) {
            rpc("credentials/set", JSONObject().put("ref", ref).put("value", value))
        }
    }

    suspend fun credentialsUnset(ref: String) {
        withContext(Dispatchers.IO) {
            rpc("credentials/unset", JSONObject().put("ref", ref))
        }
    }

    private fun parseTerminalInfo(t: JSONObject): DshTerminalInfo? {
        val id = t.optString("id", "")
        if (id.isBlank()) return null
        return DshTerminalInfo(
            id = id,
            title = t.optString("title", "终端"),
            cwd = t.optString("cwd", ""),
            cols = t.optInt("cols", 80),
            rows = t.optInt("rows", 24),
            state = t.optString("state", "running"),
            exitCode = if (t.isNull("exitCode")) null else t.optInt("exitCode"),
        )
    }
}

private fun localizedMetaText(raw: Any?): String {
    if (raw is String) return raw
    if (raw !is JSONObject) return ""
    for (key in listOf("zh", "zh-CN", "en")) {
        val value = raw.optString(key)
        if (value.isNotBlank()) return value
    }
    val keys = raw.keys()
    while (keys.hasNext()) {
        val value = raw.optString(keys.next())
        if (value.isNotBlank()) return value
    }
    return ""
}

data class DshPluginInfo(
    val entryId: String,
    val moduleName: String,
    val enabled: Boolean,
    val fiberPhase: String?,
    val title: String,
    val description: String,
    val readOnlyReason: String? = null,
)

data class DshPluginInventory(
    val entries: List<DshPluginInfo>,
    val agentPresets: Int,
    val managementAvailable: Boolean,
)

data class DshPluginToggleResult(
    val enabled: Boolean,
    val changed: Boolean,
    val application: String,
    val warningCount: Int,
)

data class DshPluginBundle(
    val name: String,
    val version: String,
    val enabled: Boolean,
    val installed: Boolean,
    val optional: Boolean,
    val removable: Boolean,
    val description: String,
)

data class DshModelOption(
    val provider: String,
    val providerName: String,
    val modelId: String,
    val displayName: String,
)

data class DshDeepseekImportLimits(
    val maxUploadBytes: Long,
    val maxSessions: Int,
    val account: Boolean,
)

data class DshDeepseekImportOutcome(
    val ok: Boolean,
    val sessionIds: List<String> = emptyList(),
    val conversationCount: Int = 0,
    val omittedByLimit: Int = 0,
    val skippedCount: Int = 0,
    val workspacePath: String? = null,
    val errorMessage: String? = null,
    val errorReason: String? = null,
)

data class DshWorkspaceEntry(
    val name: String,
    val type: String,
    val size: Long?,
)

data class DshWorkspaceFileText(
    val text: String,
    val lines: Int,
    val eof: Boolean,
    val offset: Int,
    val bytes: Long?,
)

/** Raw bytes read through the multipart `workspaceFiles/readBytes` Remote. */
data class DshWorkspaceFileBytes(
    val data: ByteArray,
    val eof: Boolean,
    val offset: Int,
    val absolutePath: String?,
    val totalBytes: Long?,
)

data class DshWorkspaceSearchMatch(
    val path: String,
    val type: String,
)

data class DshWorkspaceSearchResult(
    val matches: List<DshWorkspaceSearchMatch>,
    val truncated: Boolean,
    val incomplete: Boolean,
)

data class DshTerminalInfo(
    val id: String,
    val title: String,
    val cwd: String,
    val cols: Int,
    val rows: Int,
    val state: String,
    val exitCode: Int? = null,
)

data class DshSessionSearchHit(
    val sessionId: String,
    val snippet: String,
)

data class DshSessionSearchResult(
    val hits: List<DshSessionSearchHit>,
    val hasMore: Boolean,
)

data class DshSettingsNamespace(
    val ns: String,
    val value: JSONObject,
    val revision: Int,
)

data class DshAgentPresetRow(
    val id: String,
    val order: Int,
    val isDefault: Boolean,
)

data class DshScheduleItem(
    val id: String,
    val title: String,
    val prompt: String,
    val status: String,
    val kind: String,
    val schedule: String,
)

data class DshFileReference(
    val path: String,
    val kind: String,
)

data class DshSessionMention(
    val sessionId: String,
    val label: String,
    val displayTitle: String,
    val mention: String,
)

data class DshScheduleHistoryRecord(
    val scheduledAt: String,
    val deliveredAt: String,
    val messageId: String,
    val targetSessionId: String,
    val prompt: String,
)

data class DshScheduleHistory(
    val records: List<DshScheduleHistoryRecord>,
    val earlierRecordsUnavailable: Boolean,
    val earlierRecordsPruned: Boolean,
    val retentionDays: Int,
    val retentionRecords: Int,
)

data class DshInlineImage(
    val mediaType: String,
    val data: String,
    val name: String = "",
)

data class DshCommandOutcome(
    val commandId: String,
    val kind: String,
    val text: String,
)

data class DshUploadReceipt(
    val receiptId: String,
    val name: String,
    val bytes: Long,
    val attachmentId: String,
)

data class DshSlashCommand(
    val name: String,
    val description: String,
    val hint: String,
)

data class DshDeviceInfo(
    val id: String,
    val kind: String,
    val model: String,
    val platform: String,
    val platformVersion: String,
    val browserName: String,
    val statuses: List<String>,
    val lastLoginAt: Long,
)

data class DshDeviceList(
    val currentDeviceId: String,
    val devices: List<DshDeviceInfo>,
)

data class DshCredentialInfo(
    val configured: Boolean,
    val writable: Boolean,
)
