@file:Suppress("unused")

package dev.dsh.webnative.ui.chat

import android.graphics.BitmapFactory
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.util.Base64
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.os.Environment
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import dev.dsh.webnative.data.BackendStatus
import dev.dsh.webnative.data.DshApiClient
import dev.dsh.webnative.data.DshAuthClient
import dev.dsh.webnative.data.DshConnection
import dev.dsh.webnative.data.DshConnectionStore
import dev.dsh.webnative.data.DshHistoryRecord
import dev.dsh.webnative.data.DshImageAttachment
import dev.dsh.webnative.data.DshFileReference
import dev.dsh.webnative.data.DshSessionMention
import dev.dsh.webnative.data.DshSlashCommand
import dev.dsh.webnative.data.DshUploadReceipt
import dev.dsh.webnative.data.DshInlineImage
import dev.dsh.webnative.data.DshModelOption
import dev.dsh.webnative.data.DshRealtimeClient
import dev.dsh.webnative.data.DshProjectionSummary
import dev.dsh.webnative.data.DshWorkspaceClient
import dev.dsh.webnative.data.displayTitle
import dev.dsh.webnative.data.dshHistoryRecordFromRealtimeEvent
import dev.dsh.webnative.data.assistantStreamTextChunk
import dev.dsh.webnative.data.realtimeReconnectDelayMs
import dev.dsh.webnative.ui.automation.AutomationContent
import dev.dsh.webnative.ui.common.AutoReviewConfirmDialog
import dev.dsh.webnative.ui.common.FullAccessConfirmDialog
import dev.dsh.webnative.ui.icons.DshIcons
import dev.dsh.webnative.ui.icons.DshBrand
import dev.dsh.webnative.ui.icons.DshPermissionIcons
import dev.dsh.webnative.ui.panels.RightSidebarContent
import dev.dsh.webnative.ui.panels.describeFilePreviewError
import dev.dsh.webnative.ui.plugins.PluginsContent
import dev.dsh.webnative.ui.settings.SettingsContent
import dev.dsh.webnative.ui.sidebar.SidebarDrawer
import dev.dsh.webnative.ui.sidebar.SidebarSessionItem
import dev.dsh.webnative.ui.theme.DshColors
import dev.dsh.webnative.ui.theme.DshThemePreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

/**
 * First 1:1 target: the DSH web mobile chat conversation screen (390×844 CSS px reference).
 *
 * Geometry and colours come from the live DOM measurement captured in
 * .tmp/dsh-web-ref/refs/chat-probe*.json and the source CSS in
 * dsh-client-ui-{chat,conversation,primitives,goal}.
 */
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    initialState: ChatUiState = ChatUiState.startup(),
) {
    val scrollState = rememberScrollState()
    var ui by remember { mutableStateOf(initialState) }
    val scrimInteraction = remember { MutableInteractionSource() }
    val context = LocalContext.current
    var connection by remember { mutableStateOf(DshConnectionStore.load(context)) }
    var refreshToken by remember { mutableStateOf(0) }
    var sessionListToken by remember { mutableStateOf(0) }
    var sendingSessionId by remember { mutableStateOf<String?>(null) }
    val isSending = sendingSessionId != null && sendingSessionId == ui.selectedSessionId
    val composerScope = rememberCoroutineScope()
    var modelCatalog by remember { mutableStateOf(emptyList<DshModelOption>()) }
    var modelsFallback by remember { mutableStateOf(false) }
    var permissionChoices by remember { mutableStateOf(defaultPermissionModes) }
    var chatView by remember { mutableStateOf(0) }
    var streamingText by remember { mutableStateOf("") }
    var creatingHomeSession by remember { mutableStateOf(false) }
    var chatFontSize by remember { mutableStateOf(14) }
    var modeRestored by remember { mutableStateOf(false) }
    var workspaceRestored by remember { mutableStateOf(false) }
    var historyHasMore by remember { mutableStateOf(false) }
    var historyOldestSeq by remember { mutableStateOf<Long?>(null) }
    var loadingEarlier by remember { mutableStateOf(false) }
    var suppressAutoScrollSize by remember { mutableStateOf(-1) }
    var workspaceTitles by remember { mutableStateOf<List<String>>(emptyList()) }
    var workspacePaths by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var workspaceIds by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var pinnedSessionIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var archivedSessionIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var addWorkspaceDialogOpen by remember { mutableStateOf(false) }
    var addWorkspacePath by remember { mutableStateOf("") }
    var addWorkspaceBusy by remember { mutableStateOf(false) }
    var addWorkspaceError by remember { mutableStateOf<String?>(null) }
    var goalActionPending by remember { mutableStateOf(false) }
    var pendingUploads by remember { mutableStateOf(emptyList<DshUploadReceipt>()) }
    var pendingImages by remember { mutableStateOf(emptyList<DshInlineImage>()) }
    var uploadBusy by remember { mutableStateOf(false) }
    var uploadNotice by remember { mutableStateOf<String?>(null) }
    var attachMenuOpen by remember { mutableStateOf(false) }
    val uploadFilePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val conn = connection
        val sid = ui.selectedSessionId
        if (uri != null) {
            if (conn == null || sid.isNullOrBlank()) {
                uploadNotice = "当前会话不可上传附件"
            } else {
                uploadBusy = true
                uploadNotice = null
                composerScope.launch {
                    try {
                        val bytes = withContext(Dispatchers.IO) {
                            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                ?: throw IllegalStateException("无法读取所选文件")
                        }
                        if (bytes.size > 20_000_000) throw IllegalStateException("文件太大（上限 20MB）")
                        val name = runCatching {
                            context.contentResolver.query(
                                uri,
                                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                                null,
                                null,
                                null,
                            )?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
                        }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "attachment"
                        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                        val mime = (context.contentResolver.getType(uri) ?: "").lowercase()
                            .let { if (it == "image/jpg") "image/jpeg" else it }
                        val inlineImageTypes = setOf("image/png", "image/jpeg", "image/webp", "image/gif")
                        if (mime in inlineImageTypes) {
                            pendingImages = pendingImages + DshInlineImage(mediaType = mime, data = base64, name = name)
                            uploadNotice = null
                            Log.i("DshUpload", "image inline staged name=$name mediaType=$mime bytes=${bytes.size}")
                        } else {
                            val receipt = DshApiClient(conn).fileUploadBase64(sid, base64, name)
                            pendingUploads = pendingUploads + receipt
                            uploadNotice = null
                            Log.i("DshUpload", "fileUploads/upload ok receipt=${receipt.receiptId} name=${receipt.name} bytes=${receipt.bytes} attachment=${receipt.attachmentId}")
                        }
                    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                        uploadNotice = "上传失败：${(t.message ?: "未知错误").take(140)}"
                        Log.w("DshUpload", "fileUploads/upload failed: ${t.javaClass.simpleName}: ${t.message}")
                    }
                    uploadBusy = false
                }
            }
        }
    }
    LaunchedEffect(ui.selectedSessionId) {
        pendingUploads = emptyList()
        pendingImages = emptyList()
        uploadNotice = null
        uploadBusy = false
    }
    var mentionFiles by remember { mutableStateOf(emptyList<DshFileReference>()) }
    var mentionSessions by remember { mutableStateOf(emptyList<DshSessionMention>()) }
    var mentionError by remember { mutableStateOf<String?>(null) }
    val mentionQuery = remember(ui.draft) { mentionQueryOf(ui.draft) }
    LaunchedEffect(mentionQuery, ui.selectedSessionId, connection) {
        val q = mentionQuery
        val sid = ui.selectedSessionId
        val conn = connection
        if (q == null || sid.isNullOrBlank() || conn == null) {
            mentionFiles = emptyList()
            mentionSessions = emptyList()
            mentionError = null
            return@LaunchedEffect
        }
        delay(180)
        try {
            val files = DshApiClient(conn).fileReferencesList(sid, q)
            val sessions = DshApiClient(conn).sessionMentionCandidates(sid, q)
            mentionFiles = files
            mentionSessions = sessions
            mentionError = null
            Log.i("DshMention", "mention query='$q' files=${files.size} sessions=${sessions.size}")
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            mentionFiles = emptyList()
            mentionSessions = emptyList()
            mentionError = t.message
            Log.w("DshMention", "mention query failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
    var slashCommandList by remember { mutableStateOf(emptyList<DshSlashCommand>()) }
    val slashQuery = remember(ui.draft) { slashQueryOf(ui.draft) }
    LaunchedEffect(slashQuery, ui.selectedSessionId, connection) {
        val q = slashQuery
        val sid = ui.selectedSessionId
        val conn = connection
        if (q == null || sid.isNullOrBlank() || conn == null) {
            slashCommandList = emptyList()
            return@LaunchedEffect
        }
        delay(120)
        try {
            val all = DshApiClient(conn).commandsList(sid)
            slashCommandList = all
            Log.i("DshSlash", "commands query='$q' total=${all.size}")
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            slashCommandList = emptyList()
            Log.w("DshSlash", "commands/list failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
    val slashMatches = remember(slashQuery, slashCommandList) {
        val q = slashQuery
        if (q == null) emptyList()
        else slashCommandList.filter {
            it.name.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true)
        }
    }
    fun pickSlashCommand(name: String) {
        val draft = ui.draft
        val at = draft.indexOfLast { it == '/' || it == '／' }
        if (at >= 0) {
            ui = ui.withDraft(draft.substring(0, at) + "/" + name + " ")
            slashCommandList = emptyList()
            Log.i("DshSlash", "command picked: /$name")
        }
    }
    fun pickMention(text: String) {
        val draft = ui.draft
        val at = draft.indexOfLast { it == '@' || it == '＠' }
        if (at >= 0) {
            ui = ui.withDraft(draft.substring(0, at) + text + " ")
            mentionFiles = emptyList()
            mentionSessions = emptyList()
            mentionError = null
            Log.i("DshMention", "mention picked: ${text.take(80)}")
        }
    }

    // Fork the selected session (null atSeq = latest completed turn; a turn's
    // ProcessDone carries the turn/end seq for an exact-boundary branch).
    fun forkCurrentSession(atSeq: Long?) {
        val sourceId = ui.selectedSessionId
        val conn = connection
        if (sourceId.isNullOrBlank() || conn == null) {
            Toast.makeText(context, "当前会话不可创建分支", Toast.LENGTH_SHORT).show()
            return
        }
        composerScope.launch {
            try {
                val api = DshApiClient(conn)
                val newId = api.sessionFork(sourceId, atSeq)
                Log.i("DshBackend", "session/fork ok: $sourceId atSeq=$atSeq -> $newId")
                val latest = runCatching { api.listSessions() }.getOrNull()
                if (latest != null) {
                    Log.i("DshBackend", "session/fork list refresh ok: ${latest.size} sessions")
                }
                if (sendingSessionId == sourceId) sendingSessionId = null
                streamingText = ""
                Toast.makeText(context, if (atSeq != null) "已从该轮创建分支会话" else "已创建分支会话", Toast.LENGTH_SHORT).show()
                val selected = ui.selectSession(newId)
                ui = if (latest != null) selected.copy(sessions = latest) else selected
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshBackend", "session/fork failed: ${t.javaClass.simpleName}: ${t.message}")
                Toast.makeText(context, "创建分支会话失败：${t.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Create a blank session in the given workspace title (null = currently
    // selected workspace). Wired to the sidebar 新会话 button and the
    // per-workspace "在…中新建会话" icon.
    fun createNewChat(workspaceTitle: String?) {
        val conn = connection
        if (conn == null) {
            ui = ui.openHome()
            return
        }
        composerScope.launch {
            try {
                val api = DshApiClient(conn)
                val chosenWorkspace = workspaceTitle ?: ui.selectedWorkspace
                val cwd = workspacePaths[chosenWorkspace]?.takeIf { it.isNotBlank() }
                    ?: ui.sessions.firstOrNull { it.sessionId == ui.selectedSessionId }?.cwd
                    ?: ui.sessions.firstOrNull { !it.cwd.isNullOrBlank() }?.cwd
                val created = api.sessionCreate(cwd, agentPreset = agentPresetIdFor(ui.selectedMode))
                Log.i("DshBackend", "session/create ok: $created preset=${agentPresetIdFor(ui.selectedMode)} workspace=$chosenWorkspace cwd=$cwd")
                val latest = runCatching { api.listSessions() }.getOrNull()
                val reopened = ui.openChat()
                ui = reopened.copy(
                    sessions = latest ?: reopened.sessions,
                    selectedSessionId = created,
                    title = "新会话",
                    selectedWorkspace = chosenWorkspace,
                    goalObjective = null,
                    goalId = null,
                    goalRevision = 0,
                    goalPhase = null,
                    goalActivation = null,
                    goalMaxRounds = 0,
                    goalRoundsStarted = 0,
                    projection = null,
                    timeline = emptyList(),
                    historyLoading = true,
                    historyError = null,
                )
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshBackend", "session/create failed: ${t.javaClass.simpleName}: ${t.message}")
                ui = ui.openChat().copy(
                    backendStatus = BackendStatus.Failed("创建会话失败：${t.message ?: "未知错误"}"),
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        val savedMode = context.getSharedPreferences("dsh_ui_prefs", 0)
            .getString("selected_mode", null)
        if (!savedMode.isNullOrBlank()) ui = ui.copy(selectedMode = savedMode)
        modeRestored = true
        val savedWorkspace = context.getSharedPreferences("dsh_ui_prefs", 0)
            .getString("selected_workspace", null)
        if (!savedWorkspace.isNullOrBlank()) ui = ui.copy(selectedWorkspace = savedWorkspace)
        workspaceRestored = true
    }
    LaunchedEffect(ui.selectedMode, modeRestored) {
        if (modeRestored) {
            context.getSharedPreferences("dsh_ui_prefs", 0).edit()
                .putString("selected_mode", ui.selectedMode)
                .apply()
        }
    }
    LaunchedEffect(ui.selectedWorkspace, workspaceRestored) {
        if (workspaceRestored) {
            context.getSharedPreferences("dsh_ui_prefs", 0).edit()
                .putString("selected_workspace", ui.selectedWorkspace)
                .apply()
        }
    }

    LaunchedEffect(ui.selectedSessionId) {
        chatView = 0
        streamingText = ""
        val selectedId = ui.selectedSessionId
        if (!selectedId.isNullOrBlank()) {
            context.getSharedPreferences("dsh_ui_prefs", 0).edit()
                .putString("last_session_id", selectedId)
                .apply()
        }
    }

    LaunchedEffect(connection, sessionListToken) {
        val currentConnection = connection
        if (currentConnection == null) {
            ui = ui.copy(
                backendStatus = BackendStatus.NotConfigured,
                historyLoading = false,
            )
            return@LaunchedEffect
        }
        ui = ui.copy(backendStatus = BackendStatus.Loading)
        try {
            val fetched = DshApiClient(currentConnection).listSessions()
            Log.i("DshBackend", "session/list ok: ${fetched.size} sessions")
            for (s in fetched) {
                Log.i("DshBackend", "  ${s.sessionId} title=${s.title} blank=${s.blank} goal=${s.goalObjective?.take(24)}")
            }
            val savedId = context.getSharedPreferences("dsh_ui_prefs", 0)
                .getString("last_session_id", null)
                ?.takeIf { id -> fetched.any { it.sessionId == id } }
            val selected = ui.selectedSessionId?.takeIf { id -> fetched.any { it.sessionId == id } }
                ?: savedId
                ?: fetched.firstOrNull { it.title == ui.title }?.sessionId
                ?: fetched.firstOrNull { !it.title.isNullOrBlank() }?.sessionId
                ?: fetched.firstOrNull()?.sessionId
            Log.i("DshBackend", "session/list selected=$selected restoredLast=${savedId != null && selected == savedId}")
            ui = ui.adoptSessionList(fetched, selected)
        runCatching { DshApiClient(currentConnection).modelsCatalog() }.onSuccess { models ->
            if (models.isNotEmpty()) {
                modelCatalog = models
                modelsFallback = false
                val labels = models.map { it.displayName }.distinct()
                ui = ui.copy(
                    availableModels = labels,
                    selectedModel = ui.selectedModel ?: labels.firstOrNull(),
                )
            }
            Log.i("DshBackend", "models/catalog ok: ${models.size} models")
            }.onFailure { t -> if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshBackend", "models/catalog failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            runCatching { DshApiClient(currentConnection).permissionPresetValues() }.onSuccess { values ->
                val modes = values.mapNotNull(::permissionModeFromWire).distinct()
                if (modes.isNotEmpty()) permissionChoices = modes
                Log.i("DshBackend", "permissionPresets/catalog ok: ${values.joinToString(",")} visible=${modes.joinToString(",")}")
            }.onFailure { t -> if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshBackend", "permissionPresets/catalog failed: ${t.javaClass.simpleName}: ${t.message}")
            }
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshBackend", "session/list failed: ${t.javaClass.simpleName}: ${t.message}")
            ui = ui.copy(
                backendStatus = BackendStatus.Failed(t.message ?: "连接 DSH 失败"),
                historyLoading = false,
                historyError = t.message ?: "连接 DSH 失败",
            )
        }
    }

    // Plugin bundles can add/remove experimental presets while the app stays
    // open. Refresh the Host catalog whenever the permission picker opens so
    // the menu reflects the current Host without a process restart.
    LaunchedEffect(ui.permissionMenuOpen, connection) {
        if (!ui.permissionMenuOpen) return@LaunchedEffect
        val conn = connection ?: return@LaunchedEffect
        runCatching { DshApiClient(conn).permissionPresetValues() }.onSuccess { values ->
            val modes = values.mapNotNull(::permissionModeFromWire).distinct()
            if (modes.isNotEmpty()) permissionChoices = modes
            Log.i("DshBackend", "permissionPresets/catalog refresh on open: ${values.joinToString(",")} visible=${modes.joinToString(",")}")
        }.onFailure { t ->
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshBackend", "permissionPresets/catalog refresh failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }

    fun stringIds(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i, "")
                if (s.isNotBlank()) add(s)
            }
        }
    }

    // Apply one workspace/follow baseline value (items + pin/archive memberships).
    fun applyWorkspaceBaseline(baselineValue: JSONObject) {
        val items = baselineValue.optJSONArray("items") ?: return
        pinnedSessionIds = stringIds(baselineValue.optJSONArray("pinnedSessionIds"))
        archivedSessionIds = stringIds(baselineValue.optJSONArray("archivedSessionIds"))
        val rows = buildList {
            for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val title = item.optString("title", "").ifBlank { item.optString("path", "") }
                val path = item.optString("path", "")
                val id = item.optString("workspaceId", "")
                if (title.isNotBlank()) add(Triple(title, path, id))
            }
        }
        if (rows.isEmpty()) return
        workspaceTitles = rows.map { it.first }.distinct()
        workspacePaths = rows.associate { it.first to it.second }
        workspaceIds = rows.associate { it.first to it.third }
        if (ui.selectedWorkspace !in workspaceTitles) {
            val fallbackTitle = workspaceTitles.firstOrNull { it == "default-workspace" } ?: workspaceTitles.first()
            ui = ui.copy(selectedWorkspace = fallbackTitle)
        }
        Log.i(
            "DshWorkspace",
            "workspace/follow baseline ok: ${rows.size} workspaces pinned=${pinnedSessionIds.size} archived=${archivedSessionIds.size} titles=${workspaceTitles.joinToString("|")}",
        )
    }

    // Apply one workspace/follow frame. Returns true when the frame changes the
    // Workspace rows/order (upsert/remove/order) and a fresh baseline is needed.
    fun applyWorkspaceFrame(frame: JSONObject): Boolean {
        when (frame.optString("type")) {
            "baseline" -> applyWorkspaceBaseline(frame.optJSONObject("value") ?: return false)
            "pinned" -> {
                pinnedSessionIds = stringIds(frame.optJSONArray("pinnedSessionIds"))
                Log.i("DshWorkspace", "workspace/follow pinned: ${pinnedSessionIds.size}")
            }
            "archived" -> {
                archivedSessionIds = stringIds(frame.optJSONArray("archivedSessionIds"))
                Log.i("DshWorkspace", "workspace/follow archived: ${archivedSessionIds.size}")
            }
            "upsert", "remove", "order" -> return true
        }
        return false
    }

    // One-shot baseline refresh (used on connection and when opening the workspace menu).
    suspend fun refreshWorkspaces(conn: DshConnection) {
        val client = DshWorkspaceClient(conn)
        try {
            client.connect()
            for (frame in client.baselines) {
                applyWorkspaceFrame(frame)
            }
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshWorkspace", "workspace/follow failed: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            client.close()
        }
    }
    // Persistent workspace/follow: baseline then pinned / archived increments
    // (and a baseline refresh for workspace row changes). Reconnects with
    // capped exponential backoff when the socket closes or fails.
    LaunchedEffect(connection) {
        val conn = connection ?: return@LaunchedEffect
        var retryMs = 1000L
        while (isActive) {
            val client = DshWorkspaceClient(conn, closeAfterBaseline = false)
            try {
                client.connect()
                for (frame in client.baselines) {
                    if (applyWorkspaceFrame(frame)) refreshWorkspaces(conn)
                    retryMs = 1000L
                }
                Log.i("DshWorkspace", "workspace/follow closed; retry in ${retryMs}ms")
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshWorkspace", "workspace/follow failed: ${t.javaClass.simpleName}: ${t.message}; retry in ${retryMs}ms")
            } finally {
                client.close()
            }
            delay(retryMs)
            retryMs = (retryMs * 2).coerceAtMost(10_000L)
        }
    }
    LaunchedEffect(connection, ui.workspaceMenuOpen) {
        if (!ui.workspaceMenuOpen) return@LaunchedEffect
        refreshWorkspaces(connection ?: return@LaunchedEffect)
    }

    // Returning from Settings (e.g. after saving an API key) refreshes the
    // model menu catalog without reconnecting.
    LaunchedEffect(connection, ui.screen) {
        if (ui.screen != AppScreen.Chat) return@LaunchedEffect
        val currentConnection = connection ?: return@LaunchedEffect
        runCatching { DshApiClient(currentConnection).modelsCatalog() }.onSuccess { models ->
            if (models.isNotEmpty()) {
                modelCatalog = models
                modelsFallback = false
                val labels = models.map { it.displayName }.distinct()
                ui = ui.copy(
                    availableModels = labels,
                    selectedModel = ui.selectedModel ?: labels.firstOrNull(),
                )
            }
            Log.i("DshBackend", "models/catalog refresh ok: ${models.size} models")
        }.onFailure { t -> if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshBackend", "models/catalog refresh failed: ${t.javaClass.simpleName}: ${t.message}")
        }
        runCatching { DshApiClient(currentConnection).settingsDescribe() }.onSuccess { namespaces ->
            val theme = namespaces.firstOrNull { it.ns == "ui-theme" }?.value
            val size = theme?.optInt("fontSize", 14) ?: 14
            chatFontSize = size.coerceIn(10, 22)
            DshThemePreference.preference = theme?.optString("preference", "system") ?: "system"
            DshThemePreference.terminalFontSize = (theme?.optInt("terminalFontSize", 13) ?: 13).coerceIn(8, 24)
            DshThemePreference.codeFontSize = (theme?.optInt("codeFontSize", 11) ?: 11).coerceIn(8, 24)
            Log.i("DshTheme", "chat font size=$chatFontSize (ui-theme.fontSize) terminal=${DshThemePreference.terminalFontSize} code=${DshThemePreference.codeFontSize}")
            if (modelCatalog.isEmpty()) {
                val modelsArray = namespaces.firstOrNull { it.ns == "llm-deepseek" }?.value?.optJSONArray("models")
                val fallback = buildList {
                    if (modelsArray != null) {
                        for (i in 0 until modelsArray.length()) {
                            val item = modelsArray.optJSONObject(i) ?: continue
                            val id = item.optString("id", "")
                            if (id.isBlank()) continue
                            val name = item.optString("name", id).ifBlank { id }
                            add(DshModelOption("deepseek-official", "DeepSeek", id, name))
                        }
                    }
                }
                if (fallback.isNotEmpty()) {
                    modelCatalog = fallback
                    modelsFallback = true
                    val labels = fallback.map { it.displayName }.distinct()
                    ui = ui.copy(
                        availableModels = labels,
                        selectedModel = ui.selectedModel ?: labels.firstOrNull(),
                    )
                    ui.projection?.selectedModelId?.let { id ->
                        fallback.firstOrNull { it.modelId == id }?.displayName?.let { label ->
                            ui = ui.copy(selectedModel = label)
                        }
                    }
                    Log.i("DshBackend", "models/catalog fallback from settings: ${fallback.size} models")
                }
            }
        }.onFailure { t -> if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshTheme", "ui-theme.fontSize read failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }

    // Opening the drawer is a natural point to pick up sessions created or
    // renamed by other clients since the last list fetch.
    LaunchedEffect(ui.sidebarOpen) {
        if (!ui.sidebarOpen) return@LaunchedEffect
        val conn = connection ?: return@LaunchedEffect
        runCatching { DshApiClient(conn).listSessions() }.onSuccess { latest ->
            Log.i("DshBackend", "session/list refresh ok: ${latest.size} sessions")
            ui = ui.copy(sessions = latest)
        }.onFailure { t -> if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshBackend", "session/list refresh failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }

    // Load the selected session's projections + real history. This also runs
    // after selecting another session in the sidebar, so switching re-fetches.
    LaunchedEffect(connection, ui.selectedSessionId, refreshToken) {
        val currentConnection = connection ?: return@LaunchedEffect
        val selected = ui.selectedSessionId ?: return@LaunchedEffect
        val api = DshApiClient(currentConnection)
        ui = ui.copy(historyLoading = true, historyError = null)
        historyHasMore = false
        historyOldestSeq = null
        loadingEarlier = false
        suppressAutoScrollSize = -1
        try {
            val projection = api.sessionProjections(selected)
            Log.i(
                "DshBackend",
                "session/projections ok: turns=${projection.turns} steps=${projection.steps} " +
                    "tok/s=${projection.tokensPerSecond} total=${projection.totalTokens} " +
                    "cache=${projection.cacheHitPercent}% ctx=${projection.contextPercent}% " +
                    "perm=${projection.permission}",
            )
            val liveGoal = if (projection.goalId != null) {
                try {
                    api.goalGet(selected).also {
                        Log.i("DshGoal", "goals/get ok: phase=${it?.phase} activation=${it?.activation} rounds=${it?.roundsStarted}/${it?.maxGoalRounds}")
                    }
                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                    Log.w("DshGoal", "goals/get failed: ${t.javaClass.simpleName}: ${t.message}")
                    null
                }
            } else null
            ui = ui.copy(
                projection = projection,
                title = projection.title ?: ui.title,
                goalObjective = projection.goalObjective ?: if (projection.goalId == null) null else ui.goalObjective,
                permission = permissionModeFromWire(projection.permission) ?: ui.permission,
                selectedModel = projection.selectedModelId?.let { id ->
                    modelCatalog.firstOrNull { it.modelId == id }?.displayName ?: id
                } ?: ui.selectedModel ?: modelCatalog.firstOrNull()?.displayName,
                goalId = projection.goalId,
                goalRevision = projection.goalRevision,
                goalPhase = projection.goalPhase,
                goalActivation = liveGoal?.activation,
                goalMaxRounds = projection.goalMaxRounds,
                goalRoundsStarted = projection.goalRoundsStarted,
            )
            val allRecords = mutableListOf<DshHistoryRecord>()
            var page = api.sessionPage(selected)
            allRecords += page.records
            var pages = 1
            var before = page.records.firstOrNull()?.seq
            while (page.hasMore && before != null && pages < 20) {
                page = api.sessionPage(selected, beforeSeq = before)
                allRecords += page.records
                pages++
                before = page.records.firstOrNull()?.seq
            }
            allRecords.sortBy { it.seq }
            val mapped = buildTimelineFromHistory(allRecords)
            historyHasMore = page.hasMore
            historyOldestSeq = page.records.firstOrNull()?.seq
            Log.i(
                "DshBackend",
                "session/page ok: session=$selected pages=$pages records=${allRecords.size} mapped=${mapped.size}",
            )
            ui = ui.copy(timeline = mapped, historyRecords = allRecords, historyLoading = false, historyError = null)
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshBackend", "selected session load failed: ${t.javaClass.simpleName}: ${t.message}")
            ui = ui.copy(historyLoading = false, historyError = t.message ?: "加载会话失败")
        }
    }

    val loadEarlier: () -> Unit = loadEarlier@{
        val conn = connection
        val sid = ui.selectedSessionId
        val before = historyOldestSeq
        if (conn == null || sid == null || before == null || loadingEarlier) return@loadEarlier
        loadingEarlier = true
        composerScope.launch {
            try {
                val page = DshApiClient(conn).sessionPage(sid, beforeSeq = before)
                if (sid != ui.selectedSessionId) return@launch
                val merged = (page.records + ui.historyRecords).distinctBy { it.seq }.sortedBy { it.seq }
                historyHasMore = page.hasMore
                historyOldestSeq = page.records.firstOrNull()?.seq ?: before
                val earlierTimeline = buildTimelineFromHistory(merged)
                suppressAutoScrollSize = earlierTimeline.size
                ui = ui.copy(
                    historyRecords = merged,
                    timeline = earlierTimeline,
                    historyError = null,
                )
                Log.i(
                    "DshBackend",
                    "session/page earlier ok: session=$sid records=${page.records.size} total=${merged.size} hasMore=${page.hasMore}",
                )
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshBackend", "session/page earlier failed: ${t.javaClass.simpleName}: ${t.message}")
                ui = ui.copy(historyError = t.message ?: "加载更早消息失败")
            } finally {
                loadingEarlier = false
            }
        }
    }

    // Realtime follow stream for the selected Session. Persisted events are
    // merged into the same history list used by the HTTP page loader.
    LaunchedEffect(connection, ui.selectedSessionId) {
        val conn = connection ?: return@LaunchedEffect
        val sid = ui.selectedSessionId ?: return@LaunchedEffect
        var reconnectAttempt = 0
        while (true) {
            val realtime = DshRealtimeClient(conn, sid)
            realtime.connect()
            try {
                for (value in realtime.events) {
                reconnectAttempt = 0
                when (value.optString("type")) {
                    "ws-open" -> {
                        // The follow stream does not replay events missed during
                        // an outage: re-fetch page + projections after every
                        // (re)connect to re-sync state.
                        Log.i("DshRealtime", "ws open -> reload history & projections: $sid")
                        refreshToken += 1
                    }
                    "assistant-stream" -> {
                        val frame = value.optJSONObject("frame") ?: continue
                        when (frame.optString("type")) {
                            "start" -> {
                                streamingText = ""
                                Log.i("DshRealtime", "stream start attempt=${frame.optString("attemptId")}")
                            }
                            "chunk" -> {
                                val chunk = frame.optJSONObject("chunk") ?: continue
                                val delta = assistantStreamTextChunk(chunk)
                                if (delta.isNotEmpty()) {
                                    streamingText += delta
                                    Log.i("DshRealtime", "stream text len=${streamingText.length}")
                                }
                            }
                            "end" -> Log.i("DshRealtime", "stream end outcome=${frame.optJSONObject("outcome")?.optString("kind")}")
                        }
                    }
                    "event" -> {
                        val event = value.optJSONObject("event") ?: continue
                        val record = dshHistoryRecordFromRealtimeEvent(event)
                        if (record.seq <= 0L || ui.selectedSessionId != sid) continue
                        if (ui.historyRecords.any { it.seq == record.seq }) continue
                        val merged = (ui.historyRecords + record).sortedBy { it.seq }
                        var next = ui.copy(historyRecords = merged, timeline = buildTimelineFromHistory(merged))
                        when (record.type) {
                            "turn/start" -> next = next.copy(
                                sessions = next.sessions.map { if (it.sessionId == sid) it.copy(running = true) else it },
                            )
                            "turn/end" -> {
                                next = next.copy(
                                    sessions = next.sessions.map { if (it.sessionId == sid) it.copy(running = false) else it },
                                )
                                if (sendingSessionId == sid) sendingSessionId = null
                                streamingText = ""
                                refreshToken += 1
                                Log.i("DshRealtime", "turn/end -> Stop cleared & projection refresh: $sid")
                            }
                            "assistant/message" -> streamingText = ""
                        }
                        ui = next
                        Log.i("DshRealtime", "event ${record.type} seq=${record.seq} rows=${merged.size}")
                    }
                }
                }
            } finally {
                realtime.close()
            }
            streamingText = ""
            refreshToken += 1
            reconnectAttempt = (reconnectAttempt + 1).coerceAtMost(6)
            val reconnectDelayMs = realtimeReconnectDelayMs(reconnectAttempt)
            Log.i("DshRealtime", "stream ended; reconnect in ${reconnectDelayMs}ms attempt=$reconnectAttempt: $sid")
            delay(reconnectDelayMs)
        }
    }

    val sendFromHome: () -> Unit = sendFromHome@{
        val text = ui.draft.trim()
        val conn = connection
        if (text.isEmpty() || creatingHomeSession) return@sendFromHome
        if (conn == null) {
            ui = ui.submit(currentTimeLabel())
            return@sendFromHome
        }
        creatingHomeSession = true
        ui = ui.withDraft("")
        composerScope.launch {
            var created = ""
            try {
                val api = DshApiClient(conn)
                val cwd = workspacePaths[ui.selectedWorkspace]?.takeIf { it.isNotBlank() }
                    ?: ui.sessions.firstOrNull { it.sessionId == ui.selectedSessionId }?.cwd
                    ?: ui.sessions.firstOrNull { !it.cwd.isNullOrBlank() }?.cwd
                val presetId = agentPresetIdFor(ui.selectedMode)
                created = api.sessionCreate(cwd, agentPreset = presetId)
                Log.i("DshBackend", "session/create ok: $created preset=$presetId")
                val latest = runCatching { api.listSessions() }.getOrNull()
                Log.i("DshBackend", "session/create preset persisted=${latest?.firstOrNull { it.sessionId == created }?.agentPreset}")
                ui = ui.openChat().copy(
                    sessions = latest ?: ui.sessions,
                    selectedSessionId = created,
                    title = "新会话",
                goalObjective = null,
                goalId = null,
                goalRevision = 0,
                goalPhase = null,
                goalActivation = null,
                goalMaxRounds = 0,
                goalRoundsStarted = 0,
                    projection = null,
                    timeline = emptyList(),
                    historyRecords = emptyList(),
                    historyLoading = true,
                    historyError = null,
                    draft = "",
                )
                sendingSessionId = created
                api.sessionPrompt(created, text)
                Log.i("DshBackend", "session/prompt ok: $created")
                refreshToken += 1
                var attempts = 0
                var quiet = 0
                while (attempts < 60 && quiet < 2) {
                    delay(1200)
                    if (sendingSessionId != created) break
                    attempts++
                    refreshToken += 1
                    val rows = runCatching { api.listSessions() }.getOrNull()
                    if (rows != null) ui = ui.copy(sessions = rows)
                    val running = rows?.firstOrNull { it.sessionId == created }?.running == true
                    quiet = if (running) 0 else quiet + 1
                }
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshBackend", "home prompt failed: ${t.javaClass.simpleName}: ${t.message}")
                if (sendingSessionId == created) sendingSessionId = null
                ui = ui.withDraft(text)
            } finally {
                creatingHomeSession = false
            }
        }
    }

    val sidebarTransition = updateTransition(targetState = ui.sidebarOpen, label = "sidebar")
    val sidebarFraction by sidebarTransition.animateFloat(
        transitionSpec = {
            tween(durationMillis = 300, easing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f))
        },
        label = "sidebarFraction",
    ) { open -> if (open) 1f else 0f }

    BackHandler(
        enabled = ui.sidebarOpen || ui.permissionMenuOpen || ui.modelMenuOpen ||
            ui.workspaceMenuOpen || ui.modeMenuOpen || ui.moreMenuOpen || ui.connectionDialogOpen ||
            ui.accountMenuOpen || ui.screen == AppScreen.Home || ui.screen == AppScreen.Automation ||
            ui.screen == AppScreen.Plugins || ui.screen == AppScreen.Settings || ui.screen == AppScreen.RightSidebar,
    ) {
        ui = when {
            ui.connectionDialogOpen -> ui.copy(connectionDialogOpen = false)
            ui.accountMenuOpen -> ui.copy(accountMenuOpen = false)
            ui.sidebarOpen -> ui.closeSidebar()
            ui.permissionMenuOpen || ui.modelMenuOpen || ui.workspaceMenuOpen || ui.modeMenuOpen ||
                ui.moreMenuOpen -> ui.dismissMenus()
            ui.screen == AppScreen.Home || ui.screen == AppScreen.Automation ||
                ui.screen == AppScreen.Plugins || ui.screen == AppScreen.Settings ||
                ui.screen == AppScreen.RightSidebar ->
                ui.openChat()
            else -> ui
        }
    }

    val baseDensity = LocalDensity.current
    val chatFontScale = if (ui.screen == AppScreen.Chat) {
        baseDensity.fontScale * (chatFontSize / 14f)
    } else {
        baseDensity.fontScale
    }
    CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, chatFontScale)) {
    Box(modifier.fillMaxSize().background(DshColors.bgBase)) {
        when (ui.screen) {
            AppScreen.Home -> {
                HomeContent(
                    state = ui,
                    onStateChange = { ui = it },
                    onSendDraft = sendFromHome,
                    workspaces = workspaceTitles.ifEmpty { HOME_WORKSPACES },
                )
                if (addWorkspaceDialogOpen) {
                    AddWorkspaceDialog(
                        path = addWorkspacePath,
                        onPathChange = { addWorkspacePath = it; addWorkspaceError = null },
                        busy = addWorkspaceBusy,
                        error = addWorkspaceError,
                        onDismiss = {
                            if (!addWorkspaceBusy) {
                                addWorkspaceDialogOpen = false
                                addWorkspaceError = null
                            }
                        },
                        onConfirm = confirm@{
                            val conn = connection
                            if (conn == null) {
                                addWorkspaceError = "未连接 DSH"
                                return@confirm
                            }
                            val directory = addWorkspacePath.trim()
                            if (directory.isEmpty() || addWorkspaceBusy) return@confirm
                            addWorkspaceBusy = true
                            addWorkspaceError = null
                            composerScope.launch {
                                try {
                                    val title = DshApiClient(conn).workspaceCreate(directory)
                                    Log.i("DshWorkspace", "workspace/create ok: title=$title path=$directory")
                                    refreshWorkspaces(conn)
                                    if (title.isNotBlank()) ui = ui.copy(selectedWorkspace = title)
                                    addWorkspaceDialogOpen = false
                                    addWorkspacePath = ""
                                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                    Log.w("DshWorkspace", "workspace/create failed: ${t.javaClass.simpleName}: ${t.message}")
                                    addWorkspaceError = t.message ?: "添加工作区失败"
                                } finally {
                                    addWorkspaceBusy = false
                                }
                            }
                        },
                    )
                }
            }
            AppScreen.Automation -> AutomationContent(state = ui, connection = connection, onStateChange = { ui = it })
            AppScreen.Plugins -> PluginsContent(state = ui, onStateChange = { ui = it }, connection = connection)
            AppScreen.Settings -> SettingsContent(
                state = ui,
                onStateChange = { ui = it },
                connectionUrl = connection?.baseUrl ?: "http://127.0.0.1:53999",
                connection = connection,
            )
            AppScreen.RightSidebar -> RightSidebarContent(
                state = ui,
                connection = connection,
                onStateChange = { ui = it },
            )
            AppScreen.Chat -> {
        Column(Modifier.fillMaxSize()) {
            ChatHeader(
                title = ui.title,
                onMoreClick = { ui = ui.toggleMoreMenu() },
                onRightSidebarClick = { ui = ui.openRightSidebar() },
                selectedView = chatView,
                onViewClick = { chatView = it },
            )
            Box(Modifier.fillMaxWidth().weight(1f)) {
                if (chatView == 1) {
                    TrajectoryContent(state = ui, modifier = Modifier.fillMaxSize().padding(end = 7.dp))
                } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 7.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 32.dp),
                ) {
                    Spacer(Modifier.height(16.dp))
                    if (historyHasMore) {
                        Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                            Text(
                                if (loadingEarlier) "正在加载更早的消息…" else "加载更早的消息",
                                color = DshColors.accent,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(role = Role.Button, enabled = !loadingEarlier, onClick = loadEarlier)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        }
                    }
                    if (ui.timeline.isEmpty() && ui.historyLoading) {
                        Box(Modifier.fillMaxWidth().padding(top = 64.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "正在加载会话…",
                                color = DshColors.labelTertiary,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                            )
                        }
                    } else if (ui.timeline.isEmpty() && ui.historyError != null) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "加载会话失败：${describeFilePreviewError(ui.historyError.orEmpty())}",
                                color = DshColors.labelTertiary,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "点此重试",
                                color = DshColors.accent,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(role = Role.Button) {
                                        ui = ui.copy(historyLoading = true, historyError = null)
                                        refreshToken += 1
                                        sessionListToken += 1
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    } else {
                        if (streamingText.isEmpty()) {
                            TimelineContent(
                                ui.timeline,
                                onForkAt = { seq -> forkCurrentSession(seq) },
                                connection = connection,
                                scopeId = ui.selectedSessionId,
                            )
                        } else {
                            TimelineContent(
                                ui.timeline + ChatTimelineItem.Assistant(
                                    id = "ws-streaming",
                                    text = streamingText,
                                    gapBefore = 12.dp,
                                ),
                                onForkAt = { seq -> forkCurrentSession(seq) },
                                connection = connection,
                                scopeId = ui.selectedSessionId,
                            )
                        }
                    }
                }
                }

                // The web scroll area is 383 px wide at a 390px viewport (7px scrollbar gutter).
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(end = 7.dp),
                ) {
                    ChatComposer(
                        state = ui,
                        isSending = isSending,
                        goalPending = goalActionPending,
                        onDraftChange = { ui = ui.withDraft(it) },
                        onAttachClick = { attachMenuOpen = true },
                        mentionFiles = mentionFiles,
                        mentionSessions = mentionSessions,
                        mentionError = mentionError,
                        onMentionPick = { pickMention(it) },
                        slashCommands = slashMatches,
                        onSlashPick = { pickSlashCommand(it) },
                        pendingUploads = pendingUploads,
                        pendingImages = pendingImages,
                        uploadBusy = uploadBusy,
                        uploadNotice = uploadNotice,
                        onRemoveUpload = { id -> pendingUploads = pendingUploads.filterNot { it.receiptId == id } },
                        onRemoveImage = { index -> pendingImages = pendingImages.filterIndexed { i, _ -> i != index } },
                        hasPendingUploads = pendingUploads.isNotEmpty() || pendingImages.isNotEmpty(),
                    onPermissionClick = { ui = ui.togglePermissionMenu() },
                    onModelClick = { ui = ui.toggleModelMenu() },
                    onGoalEdit = { objective, maxRounds ->
                        val conn = connection
                        val sid = ui.selectedSessionId
                        val goalId = ui.goalId
                        if (goalActionPending) {
                            // A CAS request is already in flight; ignore the repeated tap.
                        } else if (conn == null || sid == null || goalId == null) {
                            Toast.makeText(context, "当前会话没有可编辑的目标", Toast.LENGTH_SHORT).show()
                        } else {
                            val rev = ui.goalRevision
                            goalActionPending = true
                            composerScope.launch {
                                try {
                                    DshApiClient(conn).goalsEdit(sid, goalId, rev, objective, maxRounds)
                                    Log.i("DshGoal", "goals/edit ok: $goalId rev=$rev max=$maxRounds")
                                    refreshToken += 1
                                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                    Log.w("DshGoal", "goals/edit failed: ${t.javaClass.simpleName}: ${t.message}")
                                    Toast.makeText(context, "编辑目标失败：${(t.message ?: "").take(140)}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    goalActionPending = false
                                }
                            }
                        }
                    },
                    onGoalClear = {
                        val conn = connection
                        val sid = ui.selectedSessionId
                        val goalId = ui.goalId
                        if (goalActionPending) {
                            // ignore repeated taps while a goal mutation is in flight
                        } else if (conn == null || sid == null || goalId == null) {
                            Toast.makeText(context, "当前会话没有可清除的目标", Toast.LENGTH_SHORT).show()
                        } else {
                            val rev = ui.goalRevision
                            goalActionPending = true
                            composerScope.launch {
                                try {
                                    DshApiClient(conn).goalsClear(sid, goalId, rev)
                                    Log.i("DshGoal", "goals/clear ok: $goalId rev=$rev")
                                    refreshToken += 1
                                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                    Log.w("DshGoal", "goals/clear failed: ${t.javaClass.simpleName}: ${t.message}")
                                    Toast.makeText(context, "清除目标失败：${(t.message ?: "").take(140)}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    goalActionPending = false
                                }
                            }
                        }
                    },
                    onGoalResume = {
                        val conn = connection
                        val sid = ui.selectedSessionId
                        val goalId = ui.goalId
                        if (goalActionPending) {
                            // ignore repeated taps while a goal mutation is in flight
                        } else if (conn == null || sid == null || goalId == null) {
                            Toast.makeText(context, "当前会话没有可恢复的目标", Toast.LENGTH_SHORT).show()
                        } else {
                            val rev = ui.goalRevision
                            goalActionPending = true
                            composerScope.launch {
                                try {
                                    DshApiClient(conn).goalsResume(sid, goalId, rev)
                                    Log.i("DshGoal", "goals/resume ok: $goalId rev=$rev")
                                    refreshToken += 1
                                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                    Log.w("DshGoal", "goals/resume failed: ${t.javaClass.simpleName}: ${t.message}")
                                    Toast.makeText(context, "恢复目标失败：${(t.message ?: "").take(140)}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    goalActionPending = false
                                }
                            }
                        }
                    },
                    onGoalPause = {
                        val conn = connection
                        val sid = ui.selectedSessionId
                        val goalId = ui.goalId
                        if (goalActionPending) {
                            // ignore repeated taps while a goal mutation is in flight
                        } else if (conn == null || sid == null || goalId == null) {
                            Toast.makeText(context, "当前会话没有可暂停的目标", Toast.LENGTH_SHORT).show()
                        } else {
                            val rev = ui.goalRevision
                            goalActionPending = true
                            composerScope.launch {
                                try {
                                    DshApiClient(conn).goalsPause(sid, goalId, rev)
                                    Log.i("DshGoal", "goals/pause ok: $goalId rev=$rev")
                                    refreshToken += 1
                                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                    Log.w("DshGoal", "goals/pause failed: ${t.javaClass.simpleName}: ${t.message}")
                                    Toast.makeText(context, "暂停目标失败：${(t.message ?: "").take(140)}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    goalActionPending = false
                                }
                            }
                        }
                    },
                    onSend = {
                            val text = ui.draft.trim()
                            val conn = connection
                            val sid = ui.selectedSessionId
                            if (isSending) {
                                if (conn != null && sid != null) {
                                    composerScope.launch {
                                        try {
                                            val accepted = DshApiClient(conn).sessionCancel(sid)
                                            Log.i("DshBackend", "session/cancel ok: $sid accepted=$accepted")
                                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            Log.w("DshBackend", "session/cancel failed: ${t.javaClass.simpleName}: ${t.message}")
                                        }
                                    }
                                }
                            } else if ((text.isNotEmpty() || pendingUploads.isNotEmpty() || pendingImages.isNotEmpty()) && conn != null && sid != null) {
                                ui = ui.withDraft("")
                                sendingSessionId = sid
                                composerScope.launch {
                                    try {
                                        val receipts = pendingUploads.map { it.receiptId }
                                        val images = pendingImages.toList()
                                        val commandLine = text.trim()
                                        if (commandLine.startsWith("/")) {
                                            val outcome = DshApiClient(conn).commandsExecute(sid, commandLine, receipts, images)
                                            if (outcome != null) {
                                                Log.i(
                                                    "DshCommands",
                                                    "commands/execute ok: $commandLine kind=${outcome.kind} " +
                                                        "commandId=${outcome.commandId} text=${outcome.text.take(200)}",
                                                )
                                                if (outcome.text.isNotBlank()) {
                                                    Toast.makeText(context, outcome.text.take(300), Toast.LENGTH_LONG).show()
                                                }
                                                pendingUploads = emptyList()
                                                pendingImages = emptyList()
                                                refreshToken += 1
                                                return@launch
                                            }
                                        }
                                        DshApiClient(conn).sessionPrompt(sid, text, receipts, images)
                                        Log.i("DshBackend", "session/prompt ok: $sid attachments=${receipts.size} images=${images.size}")
                                        pendingUploads = emptyList()
                                        pendingImages = emptyList()
                                        refreshToken += 1
                                        var attempts = 0
                                        var quiet = 0
                                        while (attempts < 60 && quiet < 2) {
                                            delay(1200)
                                            if (sendingSessionId != sid) break
                                            attempts++
                                            refreshToken += 1
                                            val latest = runCatching { DshApiClient(conn).listSessions() }.getOrNull()
                                            if (latest != null) ui = ui.copy(sessions = latest)
                                            val running = latest?.firstOrNull { it.sessionId == sid }?.running == true
                                            quiet = if (running) 0 else quiet + 1
                                        }
                                    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                        Log.w("DshBackend", "session/prompt failed: ${t.javaClass.simpleName}: ${t.message}")
                                        if (ui.draft.isBlank()) ui = ui.withDraft(text)
                                    } finally {
                                        if (sendingSessionId == sid) sendingSessionId = null
                                    }
                                }
                            } else {
                                ui = ui.submit(currentTimeLabel())
                            }
                        },
                    )
                }
            }
        }

        // AppFrame floats this control above the conversation header.
        SidebarOpener(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 11.dp),
            onClick = { ui = ui.toggleSidebar() },
        )
            }
        }

        // Sidebar drawer: 50% black mask + 280px panel. The web animates the
        // drawer transform and mask opacity 300ms cubic-bezier(.4,0,.2,1).
        if (sidebarFraction > 0f) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = sidebarFraction }
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(interactionSource = scrimInteraction, indication = null) {
                        ui = ui.closeSidebar()
                    },
            )
            SidebarDrawer(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .graphicsLayer { translationX = -(1f - sidebarFraction) * 280.dp.toPx() },
                onClose = { ui = ui.closeSidebar() },
                onNewChat = { createNewChat(null) },
                onWorkspaceNewChat = { name -> createNewChat(name) },
                sessions = ui.sessions.takeIf { it.isNotEmpty() }
                    ?.map { SidebarSessionItem(it.sessionId, it.displayTitle, it.running, it.cwd) },
                selectedSessionId = ui.selectedSessionId,
                onSessionClick = { id -> ui = ui.selectSession(id) },
                onMoreClick = { ui = ui.openAccountMenu() },
                onAutomationClick = { ui = ui.openAutomation() },
                onPluginsClick = { ui = ui.openPlugins() },
                connection = connection,
                onRenameSession = { id, newTitle ->
                    val conn = connection ?: throw IllegalStateException("未连接 DSH")
                    val accepted = DshApiClient(conn).sessionRename(id, newTitle)
                    Log.i("DshBackend", "session/rename ok: $id title=$accepted")
                    ui = ui.copy(
                        sessions = ui.sessions.map {
                            if (it.sessionId == id) it.copy(title = accepted) else it
                        },
                        title = if (ui.selectedSessionId == id) accepted else ui.title,
                    )
                    accepted
                },
                pinnedSessionIds = pinnedSessionIds,
                archivedSessionIds = archivedSessionIds,
                onSetPinned = { id, pin ->
                    val conn = connection
                    if (conn != null) composerScope.launch {
                        try {
                            val ids = if (pin) DshApiClient(conn).workspacePinSession(id)
                            else DshApiClient(conn).workspaceUnpinSession(id)
                            pinnedSessionIds = ids
                            Log.i("DshWorkspace", "workspace/${if (pin) "pinSession" else "unpinSession"} ok: $id pinned=${ids.size}")
                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                            Log.w("DshWorkspace", "workspace/${if (pin) "pinSession" else "unpinSession"} failed: ${t.javaClass.simpleName}: ${t.message}")
                            Toast.makeText(context, (if (pin) "置顶失败：" else "取消置顶失败：") + (t.message ?: "").take(120), Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onSetArchived = { id, archive ->
                    val conn = connection
                    if (conn != null) composerScope.launch {
                        try {
                            val running = ui.sessions.firstOrNull { it.sessionId == id }?.running == true
                            val ids = if (archive) DshApiClient(conn).workspaceArchiveSession(id, stopActivity = running)
                            else DshApiClient(conn).workspaceUnarchiveSession(id)
                            archivedSessionIds = ids
                            Log.i("DshWorkspace", "workspace/${if (archive) "archiveSession" else "unarchiveSession"} ok: $id archived=${ids.size}")
                            if (archive) {
                                ui = ui.afterArchivingSession(id, ids)
                                Log.i("DshWorkspace", "archive session selection: ${ui.selectedSessionId ?: "<home>"} screen=${ui.screen}")
                            }
                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                            Log.w("DshWorkspace", "workspace/${if (archive) "archiveSession" else "unarchiveSession"} failed: ${t.javaClass.simpleName}: ${t.message}")
                            Toast.makeText(context, (if (archive) "归档失败：" else "取消归档失败：") + (t.message ?: "").take(120), Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                workspaces = workspaceTitles,
                defaultWorkspaceTitle = workspaceTitles.firstOrNull { it == "default-workspace" } ?: "默认工作区",
                onRenameWorkspace = { name, newTitle ->
                    val conn = connection ?: throw IllegalStateException("未连接 DSH")
                    val id = workspaceIds[name] ?: throw IllegalStateException("找不到工作区：$name")
                    val accepted = DshApiClient(conn).workspaceRename(id, newTitle)
                    Log.i("DshWorkspace", "workspace/rename ok: $id title=$accepted")
                    refreshWorkspaces(conn)
                    if (ui.selectedWorkspace == name) ui = ui.copy(selectedWorkspace = accepted)
                    accepted
                },
                onDeleteWorkspace = { name ->
                    val conn = connection ?: throw IllegalStateException("未连接 DSH")
                    val id = workspaceIds[name] ?: throw IllegalStateException("找不到工作区：$name")
                    DshApiClient(conn).workspaceDelete(id)
                    Log.i("DshWorkspace", "workspace/delete ok: $id")
                    refreshWorkspaces(conn)
                },
                onMoveWorkspace = { name, beforeName ->
                    val conn = connection ?: throw IllegalStateException("未连接 DSH")
                    val id = workspaceIds[name] ?: throw IllegalStateException("找不到工作区：$name")
                    val beforeId = beforeName?.let { workspaceIds[it] ?: throw IllegalStateException("找不到工作区：$it") }
                    val ids = DshApiClient(conn).workspaceInsertBefore(id, beforeId)
                    Log.i("DshWorkspace", "workspace/insertBefore ok: $name before=$beforeName order=${ids.size}")
                    refreshWorkspaces(conn)
                },
                onAddWorkspace = { path ->
                    val conn = connection ?: throw IllegalStateException("未连接 DSH")
                    val accepted = DshApiClient(conn).workspaceCreate(path)
                    Log.i("DshWorkspace", "workspace/create ok: path=$path title=$accepted")
                    refreshWorkspaces(conn)
                    if (accepted.isNotBlank()) ui = ui.copy(selectedWorkspace = accepted)
                    accepted
                },
                workspacePaths = workspacePaths,
                onWorkspaceSelected = { name ->
                    ui = ui.selectWorkspace(name)
                    Log.i("DshWorkspace", "sidebar workspace selected: $name")
                },
            )
        }

        FadeMenuSlot(
            visible = ui.accountMenuOpen,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 46.dp),
        ) {
            AccountMenu(
                onSettings = { ui = ui.openSettings() },
                onLogin = { ui = ui.copy(accountMenuOpen = false, connectionDialogOpen = true) },
                onDismiss = { ui = ui.copy(accountMenuOpen = false) },
            )
        }

        // Popover menus (permission / model) overlay the composer. The scrim
        // dismisses them on any outside tap, mirroring the web Menu portal.
        if (ui.permissionMenuOpen || ui.modelMenuOpen || ui.workspaceMenuOpen || ui.modeMenuOpen || ui.moreMenuOpen) {
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = scrimInteraction,
                        indication = null,
                    ) { ui = ui.dismissMenus() },
            )
        }
        FadeMenuSlot(
            visible = ui.permissionMenuOpen,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    start = 64.dp,
                    bottom = if (ui.screen == AppScreen.Home) 356.dp else 72.dp,
                ),
        ) {
PermissionMenu(
    current = ui.permission,
    modes = permissionChoices,
    onSelect = { mode ->
        val previous = ui.permission
        val sessionId = ui.selectedSessionId
        val conn = connection
        ui = ui.selectPermission(mode)
        if (conn != null && sessionId != null) {
            composerScope.launch {
                try {
                    val permissionLine = "/permission ${permissionModeToWire(mode)}"
                    val outcome = DshApiClient(conn).commandsExecute(sessionId, permissionLine)
                        ?: throw IllegalStateException("unknown or malformed command: $permissionLine")
                    if (outcome.kind != "success") throw IllegalStateException(outcome.text.ifBlank { "command failed" })
                    Log.i("DshBackend", "commands/execute ok: $permissionLine kind=${outcome.kind} text=${outcome.text} session=$sessionId")
                    try {
                        val projection = DshApiClient(conn).sessionProjections(sessionId)
                        val actual = permissionModeFromWire(projection.permission)
                        Log.i("DshBackend", "permission projection after command: $actual session=$sessionId")
                        if (actual != null && ui.selectedSessionId == sessionId && ui.permission == mode && actual != mode) {
                            ui = ui.selectPermission(actual)
                        }
                    } catch (t: Throwable) {
                        if (t is kotlinx.coroutines.CancellationException) { throw t }
                        Log.w("DshBackend", "permission projection refresh failed: session=$sessionId ${t.message}")
                    }
                } catch (t: Throwable) {
                    if (t is kotlinx.coroutines.CancellationException) { throw t }
                    Log.w("DshBackend", "commands/execute failed: /permission ${permissionModeToWire(mode)} session=$sessionId ${t.message}")
                    if (ui.selectedSessionId == sessionId && ui.permission == mode) {
                        ui = ui.selectPermission(previous)
                    }
                    Toast.makeText(context, "权限切换失败：" + (t.message ?: "").take(120), Toast.LENGTH_SHORT).show()
                }
            }
        }
    },
)
        }
        FadeMenuSlot(
            visible = ui.modelMenuOpen,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    start = 71.dp,
                    bottom = if (ui.screen == AppScreen.Home) 360.dp else 76.dp,
                ),
        ) {
            ModelMenu(
                models = ui.availableModels,
                current = ui.selectedModel,
                onSelect = { name ->
                    if (modelsFallback) {
                        Log.i("DshBackend", "model select ignored: no routable provider (configure API key first)")
                        Toast.makeText(context, "请先配置 API 密钥后再选择模型", Toast.LENGTH_SHORT).show()
                        ui = ui.dismissMenus()
                        return@ModelMenu
                    }
                    val option = modelCatalog.firstOrNull { it.displayName == name }
                    val conn = connection
                    val sid = ui.selectedSessionId
                    if (option != null && conn != null && sid != null) {
                        composerScope.launch {
                            try {
                                DshApiClient(conn).sessionSelectModel(sid, option.provider, option.modelId)
                                Log.i("DshBackend", "session/selectModel ok: ${option.provider}/${option.modelId}")
                                ui = ui.selectModel(name)
                                refreshToken += 1
                            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                Log.w("DshBackend", "session/selectModel failed: ${t.javaClass.simpleName}: ${t.message}")
                                Toast.makeText(
                                    context,
                                    "模型选择失败：${(t.message ?: "未知错误").take(140)}",
                                    Toast.LENGTH_SHORT,
                                ).show()
                                ui = ui.dismissMenus()
                            }
                        }
                    } else {
                        ui = ui.selectModel(name)
                    }
                },
            )
        }
        FadeMenuSlot(
            visible = ui.workspaceMenuOpen,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 140.dp),
        ) {
            WorkspaceMenu(
                current = ui.selectedWorkspace,
                onSelect = { ui = ui.selectWorkspace(it) },
                workspaces = workspaceTitles.ifEmpty { HOME_WORKSPACES },
                onAddWorkspace = {
                    ui = ui.dismissMenus()
                    addWorkspacePath = ""
                    addWorkspaceError = null
                    addWorkspaceDialogOpen = true
                },
            )
        }
        FadeMenuSlot(
            visible = ui.modeMenuOpen,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 54.dp, bottom = 96.dp),
        ) {
            ModeMenu(
                current = ui.selectedMode,
                onSelect = { ui = ui.selectMode(it) },
            )
        }
        FadeMenuSlot(
            visible = ui.moreMenuOpen,
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 12.dp, top = 43.dp),
        ) {
            ChatMoreMenu(
                state = ui,
                onDismiss = { ui = ui.dismissMenus() },
                onForkSession = { forkCurrentSession(null) },
            )
        }
        if (ui.connectionDialogOpen) {
            ConnectionDialog(
                status = ui.backendStatus,
                onDismiss = { ui = ui.copy(connectionDialogOpen = false) },
                onConnected = { newConnection ->
                    DshConnectionStore.save(context, newConnection.baseUrl, newConnection.cookie)
                    connection = newConnection
                    ui = ui.copy(connectionDialogOpen = false)
                },
            )
        }
        if (attachMenuOpen) {
            Dialog(onDismissRequest = { attachMenuOpen = false }) {
                Column(
                    modifier = Modifier
                        .width(300.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(DshColors.bgLayer1)
                        .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                ) {
                    Text(
                        "添加附件或指令",
                        color = DshColors.labelPrimary,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    listOf("添加附件（选择文件）", "插入 @ 提及", "插入 / 指令").forEach { label ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button) {
                                    attachMenuOpen = false
                                    when (label) {
                                        "添加附件（选择文件）" -> if (!uploadBusy) uploadFilePicker.launch("*/*")
                                        "插入 @ 提及" -> ui = ui.withDraft(ui.draft + "@")
                                        else -> ui = ui.withDraft(ui.draft + "/")
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                        ) {
                            Text(label, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }
        }
    }
    }

    LaunchedEffect(ui.selectedSessionId, ui.timeline.size, scrollState.maxValue) {
        if (ui.timeline.size == suppressAutoScrollSize) return@LaunchedEffect
        if (scrollState.maxValue > 0) scrollState.scrollTo(scrollState.maxValue)
    }
}

private fun connectionStatusText(status: BackendStatus): String = when (status) {
    BackendStatus.NotConfigured -> "尚未连接 DSH"
    BackendStatus.Loading -> "正在连接…"
    is BackendStatus.Ready -> "已连接 · ${status.count} 个会话"
    is BackendStatus.Failed -> "连接失败：${describeFilePreviewError(status.message)}"
}

private fun agentPresetIdFor(label: String): String = when (label) {
    "聊天模式" -> "chat"
    "PTC 模式" -> "ptc"
    "极简模式" -> "minimal"
    "创造模式" -> "cordis"
    else -> "standard"
}

internal fun permissionModeFromWire(value: String?): PermissionMode? = when (value) {
    "read-only" -> PermissionMode.ReadOnly
    "workspace-write" -> PermissionMode.WorkspaceWrite
    "danger-full-access" -> PermissionMode.FullAccess
    "auto" -> PermissionMode.AutoReview
    else -> null
}

internal fun permissionModeToWire(mode: PermissionMode): String = when (mode) {
    PermissionMode.ReadOnly -> "read-only"
    PermissionMode.WorkspaceWrite -> "workspace-write"
    PermissionMode.FullAccess -> "danger-full-access"
    PermissionMode.AutoReview -> "auto"
}

private fun compactTokens(value: Long): String = when {
    value >= 1_000_000_000 -> String.format(Locale.US, "%.1fB", value / 1_000_000_000.0)
    value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 1_000 -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> value.toString()
}

/**
 * Native "connect DSH" panel, reached from the sidebar's bottom 更多 row.
 * Pastes the tokenised entry URL printed by `dsh web`; DshAuthClient performs
 * the token → dsh-auth cookie exchange and validates it with session/list.
 */
@Composable
private fun ConnectionDialog(
    status: BackendStatus,
    onDismiss: () -> Unit,
    onConnected: (DshConnection) -> Unit,
) {
    var entry by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    Dialog(
        onDismissRequest = { if (!busy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val shape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(shape)
                .background(DshColors.bgLayer2)
                .border(0.5.dp, DshColors.borderL3, shape)
                .padding(20.dp),
        ) {
            Text(
                "连接 DSH",
                color = DshColors.labelPrimary,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "粘贴 dsh web 输出的入口链接（带 token 参数）。应用会用 token 换取 dsh-auth cookie，并只保存在这台设备上。",
                color = DshColors.labelSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DshColors.bgLayer3)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (entry.isEmpty()) {
                    Text(
                        "http://127.0.0.1:53999/?token=…",
                        color = DshColors.labelCaption,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = entry,
                    onValueChange = { entry = it; error = null },
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                connectionStatusText(status),
                color = if (status is BackendStatus.Failed) DshColors.error else DshColors.labelTertiary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            if (error != null) {
                Spacer(Modifier.height(4.dp))
                Text(describeFilePreviewError(error!!), color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, enabled = !busy, onClick = onDismiss)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (busy) DshColors.bgLayer3 else DshColors.buttonPrimaryFill)
                        .clickable(role = Role.Button, enabled = !busy && entry.isNotBlank()) {
                            scope.launch {
                                busy = true
                                error = null
                                try {
                                    val conn = DshAuthClient().exchangeEntryUrl(entry.trim())
                                    DshApiClient(conn).listSessions()
                                    onConnected(conn)
                                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                    error = t.message ?: t.javaClass.simpleName
                                } finally {
                                    busy = false
                                }
                            }
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (busy) "连接中…" else "连接",
                        color = if (busy) DshColors.labelTertiary else DshColors.buttonPrimaryText,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

private fun currentTimeLabel(): String =
    java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))

/**
 * The web MenuSurface fades in 40ms ease-out and out 80ms ease-in.
 * The outer Box keeps the menu's anchor/padding even while the menu is hidden.
 */
@Composable
private fun FadeMenuSlot(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(40, easing = CubicBezierEasing(0f, 0f, 0.58f, 1f))),
            exit = fadeOut(tween(80, easing = CubicBezierEasing(0.42f, 0f, 1f, 1f))),
        ) {
            content()
        }
    }
}

/**
 * Home / new-chat hero, measured from the live DOM
 * (`docs/reference/measurements/home-clean-metrics.json`).
 *
 * 40px AppFrame strip + a 383px-wide column centered in the remaining 804px:
 * headline block 44 (32 + 12) → 12 → workspace row 28 → 8 → hero card 116 → 32.
 */
@Composable
private fun HomeContent(
    state: ChatUiState,
    onStateChange: (ChatUiState) -> Unit,
    onSendDraft: (() -> Unit)? = null,
    workspaces: List<String> = HOME_WORKSPACES,
) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(40.dp))
            Box(Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    modifier = Modifier.align(Alignment.Center).width(383.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HeroHeadline()
                    Spacer(Modifier.height(12.dp))
                    Spacer(Modifier.height(12.dp))
                    HeroWorkspaceRow(state, onStateChange, workspaces)
                    Spacer(Modifier.height(8.dp))
                    HeroComposer(state, onStateChange, onSendDraft)
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
        SidebarOpener(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 11.dp),
            onClick = { onStateChange(state.toggleSidebar()) },
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 12.dp, top = 11.dp)
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button) { onStateChange(state.openRightSidebar()) },
            contentAlignment = Alignment.Center,
        ) {
            DshIcon(
                DshIcons.panelLeftOutlineRegular,
                DshColors.labelSecondary,
                Modifier.size(16.dp),
                "打开右侧边栏",
                flipHorizontal = true,
            )
        }
    }
}

@Composable
private fun HeroHeadline() {
    Row(Modifier.height(32.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = DshBrand.whale,
            contentDescription = null,
            tint = DshColors.labelPrimary,
            modifier = Modifier.width(34.dp).height(25.dp),
        )
        Spacer(Modifier.width(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "探索未至之境",
                color = DshColors.labelPrimary,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.width(7.dp))
            Box(
                modifier = Modifier
                    .height(21.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF34415B))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "预览版",
                    color = Color.White,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun HeroWorkspaceRow(state: ChatUiState, onStateChange: (ChatUiState) -> Unit, workspaces: List<String>) {
    Row(
        modifier = Modifier.fillMaxWidth().height(28.dp).padding(start = 20.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeroSelect(DshIcons.folderCloseRegular, state.selectedWorkspace) {
            onStateChange(state.toggleWorkspaceMenu())
        }
        Spacer(Modifier.width(2.dp))
        HeroSelect(DshIcons.agentPresetOutlineRegular, state.selectedMode) {
            onStateChange(state.toggleModeMenu())
        }
    }
}

@Composable
private fun HeroSelect(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.height(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(8.dp))
        DshIcon(icon, DshColors.labelPrimary, Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = DshColors.labelPrimary,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(4.dp))
        DshIcon(DshIcons.chevronDownOutlineRegular, DshColors.labelPrimary, Modifier.size(14.dp))
        Spacer(Modifier.width(8.dp))
    }
}

@Composable
private fun HeroComposer(
    state: ChatUiState,
    onStateChange: (ChatUiState) -> Unit,
    onSendDraft: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(116.dp)
            .clip(shape)
            .background(DshColors.bubble)
            .border(0.5.dp, DshColors.borderL2, shape)
            .padding(top = 8.dp),
    ) {
        HeroEditor(
            draft = state.draft,
            onDraftChange = { onStateChange(state.withDraft(it)) },
            onSend = { if (onSendDraft != null) onSendDraft() else onStateChange(state.submit(currentTimeLabel())) },
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(44.dp).padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(DshColors.bgLayer3).clickable(role = Role.Button) {
                    onStateChange(state.withDraft(state.draft + "@"))
                },
                contentAlignment = Alignment.Center,
            ) {
                DshIcon(DshIcons.plusOutlineMedium, DshColors.labelPrimary, Modifier.size(16.dp), "添加文件或调用指令")
            }
            Spacer(Modifier.width(8.dp))
            PermissionTrigger(state.permission, state.permissionMenuOpen) {
                onStateChange(state.togglePermissionMenu())
            }
            Spacer(Modifier.weight(1f))
            ModelTrigger(state.selectedModel, state.modelMenuOpen) {
                onStateChange(state.toggleModelMenu())
            }
            Spacer(Modifier.width(16.dp))
            SendButton(enabled = state.canSend) {
                if (onSendDraft != null) onSendDraft() else onStateChange(state.submit(currentTimeLabel()))
            }
        }
    }
}

@Composable
private fun HeroEditor(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth().height(52.dp).padding(start = 14.dp, end = 12.dp, top = 4.dp),
    ) {
        if (draft.isEmpty()) {
            Text(
                text = "描述你想要构建的内容, / 调用指令, @ 文件或\n对话",
                color = DshColors.labelCaption,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.2).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        BasicTextField(
            value = draft,
            onValueChange = onDraftChange,
            textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp),
            visualTransformation = MentionHighlightTransformation,
            cursorBrush = SolidColor(DshColors.accent),
            singleLine = false,
            maxLines = 2,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ChatHeader(
    title: String,
    onMoreClick: () -> Unit = {},
    onRightSidebarClick: () -> Unit = {},
    selectedView: Int = 0,
    onViewClick: (Int) -> Unit = {},
) {
    Box(Modifier.fillMaxWidth().height(76.dp)) {
        // 0.5px rule at the bottom of the header; the active tab bar paints over it.
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(0.5.dp)
                .background(DshColors.borderL3),
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 48.dp, top = 11.dp, end = 12.dp)
                .fillMaxWidth()
                .height(28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            HeaderAction(DshIcons.flatListOutlineRegular, "会话面板")
            Spacer(Modifier.width(8.dp))
            HeaderAction(DshIcons.ellipsisOutlineRegular, "更多操作", onClick = onMoreClick)
            Spacer(Modifier.width(8.dp))
            HeaderAction(DshIcons.panelLeftOutlineRegular, "打开右侧边栏", flip = true, onClick = onRightSidebarClick)
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 10.dp, top = 40.dp)
                .height(35.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ChatTab("对话", active = selectedView == 0) { onViewClick(0) }
            Spacer(Modifier.width(12.dp))
            ChatTab("轨迹", active = selectedView == 1) { onViewClick(1) }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.padding(top = 7.dp).size(22.dp).clip(RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                DshIcon(DshIcons.ellipsisOutlineRegular, DshColors.labelSecondary, Modifier.size(16.dp), "更多会话视图")
            }
        }
    }
}

@Composable
private fun ChatTab(label: String, active: Boolean, onClick: () -> Unit = {}) {
    Box(
        Modifier.width(46.dp).height(35.dp).clip(RoundedCornerShape(8.dp))
            .selectable(selected = active, role = Role.Tab, onClick = onClick),
    ) {
        Text(
            text = label,
            color = if (active) DshColors.accent else DshColors.labelTertiary,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp),
        )
        if (active) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 1.dp)
                    .width(26.dp)
                    .height(2.dp)
                    .background(DshColors.accent, RoundedCornerShape(2.dp)),
            )
        }
    }
}

@Composable
private fun HeaderAction(
    icon: ImageVector,
    contentDescription: String,
    flip: Boolean = false,
    onClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        DshIcon(icon, DshColors.labelSecondary, Modifier.size(16.dp), contentDescription, flip)
    }
}

@Composable
internal fun SidebarOpener(modifier: Modifier, onClick: () -> Unit = {}) {
    Box(
        modifier = modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        DshIcon(DshIcons.panelLeftOutlineRegular, DshColors.labelSecondary, Modifier.size(16.dp), "打开侧边栏")
    }
}

@Composable
private fun DshIcon(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    flipHorizontal: Boolean = false,
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = if (flipHorizontal) modifier.graphicsLayer { scaleX = -1f } else modifier,
    )
}

/** Renders the conversation flow from state (currently the frozen v1 sample). */
@Composable
private fun TimelineContent(
    items: List<ChatTimelineItem>,
    onForkAt: (Long) -> Unit = {},
    connection: DshConnection? = null,
    scopeId: String? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        items.forEach { item ->
            if (item.gapBefore > 0.dp) Spacer(Modifier.height(item.gapBefore))
            when (item) {
                is ChatTimelineItem.ProcessDone -> ProcessSummaryRow(item.label, atSeq = item.atSeq, onForkAt = onForkAt)
                is ChatTimelineItem.Assistant -> AssistantMarkdown(item.text)
                is ChatTimelineItem.User -> {
                    UserBubble(item.text)
                    MetaRow(item.time, copyText = item.text, modifier = Modifier.padding(top = 6.dp))
                }
                is ChatTimelineItem.Stopped -> StopProcessRow()
                is ChatTimelineItem.ProcessSummary -> ProcessSummaryRow(
                    item.label,
                    details = item.details,
                    connection = connection,
                    scopeId = scopeId,
                )
                is ChatTimelineItem.Error -> TurnErrorBlock(item.title, item.message)
            }
        }
        Spacer(Modifier.height(8.dp))
        // Room for the sticky composer stack (172dp) plus its breathing gap.
        Spacer(Modifier.height(185.dp))
    }
}

@Composable
private fun AssistantMarkdown(text: String) {
    MarkdownContent(text, Modifier.fillMaxWidth())
}

@Composable
private fun UserBubble(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Box(
            modifier = Modifier
                .width(261.58.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DshColors.bubble)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(
                text = text,
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
            )
        }
    }
}

@Composable
private fun MetaRow(time: String, copyText: String, modifier: Modifier = Modifier) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Row(
        modifier = modifier.fillMaxWidth().height(28.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = time,
            color = DshColors.labelTertiary,
            fontSize = 13.sp,
            lineHeight = 24.sp,
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button) {
                    clipboard.setText(AnnotatedString(copyText))
                    Log.i("DshClipboard", "copied message chars=${copyText.length}")
                    Toast.makeText(context, "已复制消息", Toast.LENGTH_SHORT).show()
                },
            contentAlignment = Alignment.Center,
        ) {
            DshIcon(DshIcons.copyOutlineRegular, DshColors.labelTertiary, Modifier.size(16.dp), "复制")
        }
    }
}

/**
 * Settled turn disclosure, stopped variant: 33px high, 24px text, 8px bottom
 * padding and a 0.5px rule (TurnProcessNodeView.module.css .root).
 */
@Composable
private fun StopProcessRow(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(32.5.dp)) {
            Text(
                text = "已停止",
                color = DshColors.labelTertiary,
                fontSize = 14.sp,
                lineHeight = 24.sp,
                modifier = Modifier.align(Alignment.TopStart),
            )
        }
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(DshColors.borderL2))
    }
}

/** "执行了命令，已写入文件，已读取文件等" process summary row. Tap to open tool details. */
@Composable
private fun ProcessSummaryRow(
    text: String,
    modifier: Modifier = Modifier,
    details: List<ToolCallDetail> = emptyList(),
    atSeq: Long? = null,
    onForkAt: (Long) -> Unit = {},
    connection: DshConnection? = null,
    scopeId: String? = null,
) {
    var showDetails by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 24.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(role = Role.Button, enabled = details.isNotEmpty()) { showDetails = true },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DshIcon(DshIcons.apiOutlineRegular, DshColors.labelTertiary, Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            color = DshColors.labelTertiary,
            fontSize = 14.sp,
            lineHeight = 24.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (details.isNotEmpty()) {
            Text(
                text = "${details.size} 项 ›",
                color = DshColors.labelTertiary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
        if (atSeq != null) {
            Spacer(Modifier.width(6.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(role = Role.Button) { onForkAt(atSeq) }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DshIcon(DshIcons.branchOutlineRegular, DshColors.labelTertiary, Modifier.size(13.dp))
                Spacer(Modifier.width(2.dp))
                Text("分支", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
    if (showDetails) {
        ToolDetailsDialog(details, connection, scopeId) { showDetails = false }
    }
}

@Composable
private fun ToolDetailsDialog(
    details: List<ToolCallDetail>,
    connection: DshConnection?,
    scopeId: String?,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(details) { mutableStateOf(false) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(340.dp)
                .heightIn(max = 560.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DshColors.bgLayer1)
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                .padding(14.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("工具调用详情", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(6.dp))
                Text("${details.size} 项", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    if (copied) "已复制" else "复制",
                    color = if (copied) DshColors.labelTertiary else DshColors.accent,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier
                        .clickable(role = Role.Button) {
                            clipboard.setText(AnnotatedString(toolDetailsAsText(details)))
                            copied = true
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
                Text(
                    "关闭",
                    color = DshColors.accent,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.clickable(role = Role.Button, onClick = onDismiss).padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                details.forEach { detail ->
                    ToolCallDetailCard(detail, connection, scopeId)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

internal fun toolTypeLabel(name: String): String? {
    val lower = name.lowercase()
    return when {
        "diff" in lower || "patch" in lower || "edit" in lower || "write" in lower -> "编辑"
        "bash" in lower || "pwsh" in lower || "shell" in lower || "terminal" in lower || "command" in lower -> "终端"
        "read_image" in lower || "image" in lower -> "图片"
        "search" in lower || "grep" in lower || "glob" in lower || "find" in lower -> "搜索"
        "read" in lower || "view" in lower -> "读取"
        else -> null
    }
}

internal fun prettyToolArguments(raw: String): String {
    if (raw.isBlank()) return raw
    val text = raw.trim()
    if (text == "{}" || text == "[]") return text
    if (!text.startsWith("{") && !text.startsWith("[")) return raw
    val out = StringBuilder()
    var depth = 0
    var inString = false
    var escaped = false
    for (ch in text) {
        if (inString) {
            out.append(ch)
            if (escaped) escaped = false
            else if (ch == '\\') escaped = true
            else if (ch == '"') inString = false
            continue
        }
        when (ch) {
            '"' -> { inString = true; out.append(ch) }
            '{', '[' -> { depth++; out.append(ch).append('\n').append("  ".repeat(depth)) }
            '}', ']' -> {
                depth--
                if (depth < 0) return raw
                out.append('\n').append("  ".repeat(depth)).append(ch)
            }
            ',' -> out.append(",\n").append("  ".repeat(depth))
            ':' -> out.append(": ")
            ' ', '\n', '\r', '\t' -> {}
            else -> out.append(ch)
        }
    }
    if (depth != 0 || inString || escaped) return raw
    return out.toString()
}

internal fun normalizeAutoReviewReason(reason: String?): String? =
    reason?.trim()?.replace(Regex("[\\r\\n\\u2028\\u2029]+"), " ")?.takeIf { it.isNotEmpty() }

internal fun autoReviewDenialOutput(reason: String?): String =
    "工具未执行。原因：${normalizeAutoReviewReason(reason) ?: "Auto review 未授权此次操作"}"

internal fun toolDetailsAsText(details: List<ToolCallDetail>): String =
    details.joinToString("\n\n") { detail ->
        buildString {
            appendLine(
                detail.name.ifBlank { "工具" } + when {
                    detail.autoReviewDenied -> "（Auto review 已拒绝）"
                    detail.isError -> "（失败）"
                    else -> ""
                },
            )
            appendLine("参数：")
            appendLine(prettyToolArguments(detail.arguments).ifBlank { "(空)" })
            val result = detail.resultText
            if (result != null) {
                if (detail.autoReviewDenied) {
                    appendLine("结果：")
                    append(autoReviewDenialOutput(detail.autoReviewReason))
                } else {
                    appendLine(if (detail.isError) "错误输出：" else "结果：")
                    append(result.ifEmpty { "(空)" })
                }
            }
        }.trimEnd()
    }

internal fun looksLikeDiff(text: String): Boolean =
    text.lineSequence().any { it.startsWith("@@") } ||
        text.lineSequence().any { (it.startsWith("+") && !it.startsWith("+++")) || (it.startsWith("-") && !it.startsWith("---")) }

internal fun diffHighlighted(text: String) = buildAnnotatedString {
    append(text)
    var offset = 0
    text.lineSequence().forEach { line ->
        val color = when {
            line.startsWith("@@") -> DshColors.accent
            line.startsWith("+") && !line.startsWith("+++") -> Color(0xFF2E9E5B)
            line.startsWith("-") && !line.startsWith("---") -> DshColors.error
            else -> null
        }
        if (color != null && line.isNotEmpty()) addStyle(SpanStyle(color = color), offset, offset + line.length)
        offset += line.length + 1
    }
}

@Composable
private fun ToolCallDetailCard(detail: ToolCallDetail, connection: DshConnection?, scopeId: String?) {
    var expanded by remember(detail.callId) { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DshColors.bgLayer2)
            .border(0.5.dp, DshColors.borderL2, shape)
            .padding(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = detail.name.ifBlank { "工具" },
                color = DshColors.labelPrimary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
            )
            val typeLabel = toolTypeLabel(detail.name)
            if (typeLabel != null) {
                Spacer(Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(DshColors.bgLayer3)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(typeLabel, color = DshColors.labelSecondary, fontSize = 9.sp, lineHeight = 12.sp)
                }
            }
            if (detail.isError) {
                Spacer(Modifier.width(6.dp))
                Text(
                    if (detail.autoReviewDenied) "Auto review 已拒绝" else "失败",
                    color = DshColors.error,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = if (expanded) "收起" else "展开",
                color = DshColors.accent,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.clickable(role = Role.Button) { expanded = !expanded }.padding(horizontal = 4.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text("参数", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
        Text(
            text = prettyToolArguments(detail.arguments).ifBlank { "(空)" },
            color = DshColors.labelSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (detail.resultText != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    detail.autoReviewDenied -> "结果"
                    detail.isError -> "错误输出"
                    else -> "结果"
                },
                color = DshColors.labelTertiary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            )
            val resultText = if (detail.autoReviewDenied) {
                autoReviewDenialOutput(detail.autoReviewReason)
            } else {
                detail.resultText.orEmpty()
            }
            if (!detail.isError && looksLikeDiff(resultText)) {
                Text(
                    text = diffHighlighted(resultText),
                    color = DshColors.labelSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = if (expanded) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Text(
                    text = resultText.ifEmpty { "(空)" },
                    color = if (detail.isError && !detail.autoReviewDenied) DshColors.error else DshColors.labelSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = if (expanded) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        detail.images.forEach { image ->
            Spacer(Modifier.height(6.dp))
            ToolImagePreview(image, connection, scopeId)
        }
    }
}

@Composable
private fun ToolImagePreview(
    image: DshImageAttachment,
    connection: DshConnection?,
    scopeId: String?,
) {
    var bitmap by remember(image.attachmentId, connection, scopeId) { mutableStateOf<ImageBitmap?>(null) }
    var error by remember(image.attachmentId, connection, scopeId) { mutableStateOf<String?>(null) }
    var loading by remember(image.attachmentId, connection, scopeId) { mutableStateOf(false) }
    LaunchedEffect(image.attachmentId, connection, scopeId) {
        val conn = connection
        if (conn == null || scopeId.isNullOrBlank()) {
            error = "未连接 DSH"
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            val bytes = DshApiClient(conn).sessionReadAttachment(scopeId, image)
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            if (decoded == null) error = "无法解码图片" else bitmap = decoded
            Log.i("DshTools", "session/attachment ok: ${image.mediaType} bytes=${bytes.size} decoded=${decoded != null}")
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            error = t.message ?: "加载失败"
            Log.w("DshTools", "session/attachment failed: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            loading = false
        }
    }
    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = ("工具图片 " + image.name.ifBlank { image.mediaType }).trim(),
            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Fit,
        )
    } else {
        Text(
            if (loading) "正在加载图片…" else "图片加载失败：${error ?: "未知错误"}",
            color = DshColors.labelTertiary,
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
    }
}

@Composable
private fun TurnErrorBlock(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Box(Modifier.padding(top = 5.dp).width(10.dp), contentAlignment = Alignment.TopStart) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(DshColors.error))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = DshColors.error, fontWeight = FontWeight.SemiBold)) {
                    append(title)
                }
                append(" ")
                append(message)
            },
            color = DshColors.labelSecondary,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun mentionQueryOf(draft: String): String? {
    val at = draft.indexOfLast { it == '@' || it == '＠' }
    if (at < 0) return null
    if (at > 0 && !draft[at - 1].isWhitespace()) return null
    val tail = draft.substring(at + 1)
    if (tail.any { it.isWhitespace() }) return null
    return tail
}

private fun slashQueryOf(draft: String): String? {
    val at = draft.indexOfLast { it == '/' || it == '／' }
    if (at < 0) return null
    if (at > 0 && !draft[at - 1].isWhitespace()) return null
    val tail = draft.substring(at + 1)
    if (tail.any { it.isWhitespace() }) return null
    return tail
}

@Composable
private fun PendingUploadsRow(
    uploads: List<DshUploadReceipt>,
    images: List<DshInlineImage>,
    busy: Boolean,
    notice: String?,
    onRemove: (String) -> Unit,
    onRemoveImage: (Int) -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 4.dp)
            .clip(shape)
            .background(DshColors.bgLayer1)
            .border(1.dp, DshColors.borderL3, shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        if (busy) {
            Text("正在上传附件…", color = DshColors.labelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
        }
        uploads.forEach { upload ->
            Row(Modifier.fillMaxWidth().heightIn(min = 26.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("附件", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    upload.name,
                    color = DshColors.labelPrimary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text("${upload.bytes} B", color = DshColors.labelTertiary, fontSize = 10.sp, lineHeight = 15.sp)
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { onRemove(upload.receiptId) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("×", color = DshColors.labelSecondary, fontSize = 15.sp, lineHeight = 18.sp)
                }
            }
        }
        images.forEachIndexed { index, image ->
            Row(Modifier.fillMaxWidth().heightIn(min = 26.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("图片", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    image.name.ifBlank { "image-${index + 1}" },
                    color = DshColors.labelPrimary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${image.mediaType.removePrefix("image/")} ${image.data.length * 3 / 4} B",
                    color = DshColors.labelTertiary,
                    fontSize = 10.sp,
                    lineHeight = 15.sp,
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { onRemoveImage(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("×", color = DshColors.labelSecondary, fontSize = 15.sp, lineHeight = 18.sp)
                }
            }
        }
        if (notice != null) {
            Text(notice, color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun SlashCommandPickerCard(commands: List<DshSlashCommand>, onPick: (String) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 6.dp)
            .clip(shape)
            .background(DshColors.bgLayer1)
            .border(1.dp, DshColors.borderL3, shape)
            .heightIn(max = 300.dp),
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 4.dp)) {
            Text(
                "指令",
                color = DshColors.labelTertiary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
            commands.take(8).forEach { command ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onPick(command.name) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        "/" + command.name,
                        color = DshColors.labelPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                    if (command.description.isNotBlank()) {
                        Text(
                            command.description,
                            color = DshColors.labelTertiary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MentionPickerCard(
    files: List<DshFileReference>,
    sessions: List<DshSessionMention>,
    error: String?,
    onPick: (String) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 6.dp)
            .clip(shape)
            .background(DshColors.bgLayer1)
            .border(1.dp, DshColors.borderL3, shape)
            .heightIn(max = 300.dp),
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 4.dp)) {
            if (files.isNotEmpty()) {
                Text(
                    "文件与目录",
                    color = DshColors.labelTertiary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
                files.take(8).forEach { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onPick("@" + file.path) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (file.kind == "directory") "目录" else "文件",
                            color = DshColors.labelTertiary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.width(36.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            file.path,
                            color = DshColors.labelPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            if (sessions.isNotEmpty()) {
                Text(
                    "会话",
                    color = DshColors.labelTertiary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
                sessions.take(8).forEach { session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onPick(session.mention) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "会话",
                            color = DshColors.labelTertiary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.width(36.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            session.displayTitle.ifBlank { session.label },
                            color = DshColors.labelPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            if (error != null) {
                Text(
                    "提及搜索失败：$error",
                    color = DshColors.error,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatComposer(
    state: ChatUiState,
    isSending: Boolean = false,
    goalPending: Boolean = false,
    onDraftChange: (String) -> Unit,
    onAttachClick: () -> Unit,
    onPermissionClick: () -> Unit,
    onModelClick: () -> Unit,
    onSend: () -> Unit,
    onGoalEdit: (String, Int?) -> Unit = { _, _ -> },
    onGoalClear: () -> Unit = {},
    onGoalResume: () -> Unit = {},
    onGoalPause: () -> Unit = {},
    mentionFiles: List<DshFileReference> = emptyList(),
    mentionSessions: List<DshSessionMention> = emptyList(),
    mentionError: String? = null,
    onMentionPick: (String) -> Unit = {},
    slashCommands: List<DshSlashCommand> = emptyList(),
    onSlashPick: (String) -> Unit = {},
    pendingUploads: List<DshUploadReceipt> = emptyList(),
    pendingImages: List<DshInlineImage> = emptyList(),
    uploadBusy: Boolean = false,
    uploadNotice: String? = null,
    onRemoveUpload: (String) -> Unit = {},
    onRemoveImage: (Int) -> Unit = {},
    hasPendingUploads: Boolean = false,
) {
    Column(Modifier.fillMaxWidth()) {
        if (pendingUploads.isNotEmpty() || pendingImages.isNotEmpty() || uploadBusy || uploadNotice != null) {
            PendingUploadsRow(pendingUploads, pendingImages, uploadBusy, uploadNotice, onRemoveUpload, onRemoveImage)
        }
        if (slashQueryOf(state.draft) != null && slashCommands.isNotEmpty()) {
            SlashCommandPickerCard(slashCommands, onSlashPick)
        }
        if (mentionFiles.isNotEmpty() || mentionSessions.isNotEmpty() || mentionError != null) {
            MentionPickerCard(mentionFiles, mentionSessions, mentionError, onMentionPick)
        }
        if (state.goalObjective != null && state.goalPhase != "complete") {
            GoalBar(
                objective = state.goalObjective,
                phase = state.goalPhase,
                activation = state.goalActivation,
                pending = goalPending,
                maxRounds = state.goalMaxRounds,
                onEdit = onGoalEdit,
                onClear = onGoalClear,
                onResume = onGoalResume,
                onPause = onGoalPause,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            )
            Spacer(Modifier.height(6.dp))
        }
        InputBar(
            state = state,
            isSending = isSending,
            onDraftChange = onDraftChange,
            onAttachClick = onAttachClick,
            onPermissionClick = onPermissionClick,
            onModelClick = onModelClick,
            onSend = onSend,
            hasPendingUploads = hasPendingUploads,
        )
    }
}

@Composable
private fun GoalBar(
    objective: String? = null,
    phase: String? = null,
    activation: String? = null,
    pending: Boolean = false,
    maxRounds: Int = 0,
    onEdit: (String, Int?) -> Unit = { _, _ -> },
    onClear: () -> Unit = {},
    onResume: () -> Unit = {},
    onPause: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var editing by remember { mutableStateOf(false) }
    var editDraft by remember { mutableStateOf("") }
    var editMaxRounds by remember { mutableStateOf("") }
    var confirmingClear by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val label = if (phase == null) "待继续的目标" else goalStripLabel(phase, activation)
    val showsResume = goalShowsResume(phase, activation)
    val toggleEnabled = goalToggleEnabled(phase, activation, pending)
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(DshColors.menuSurface)
            .border(0.5.dp, DshColors.borderL1, shape)
            .padding(start = 12.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DshIcon(DshIcons.goalOutlineRegular, DshColors.labelTertiary, Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            color = DshColors.labelPrimary,
            fontSize = 13.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = objective ?: SampleChat.GOAL_OBJECTIVE,
            color = DshColors.labelPrimaryDimmed,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            GoalAction(DshIcons.editOutlineRegular, "编辑目标", enabled = !pending) {
                editDraft = objective.orEmpty()
                editMaxRounds = if (maxRounds > 0) maxRounds.toString() else ""
                editing = true
            }
            GoalAction(DshIcons.trashOutlineRegular, "清除目标", enabled = !pending) { confirmingClear = true }
            if (showsResume) {
                GoalAction(DshIcons.playOutlineRegular, "恢复目标", enabled = toggleEnabled) { onResume() }
            } else {
                GoalAction(DshIcons.pauseOutlineRegular, "暂停目标", enabled = toggleEnabled) { onPause() }
            }
        }
    }
    if (editing) {
        EditGoalDialog(
            draft = editDraft,
            onDraftChange = { editDraft = it },
            maxRoundsDraft = editMaxRounds,
            onMaxRoundsDraftChange = { editMaxRounds = it.filter { ch -> ch.isDigit() }.take(6) },
            pending = pending,
            onDismiss = { if (!pending) editing = false },
            onConfirm = {
                val next = editDraft.trim()
                val rounds = editMaxRounds.toIntOrNull()
                if (next.isNotEmpty() && (editMaxRounds.isBlank() || (rounds != null && rounds > 0))) {
                    editing = false
                    onEdit(next, rounds?.takeIf { it > 0 })
                }
            },
        )
    }
    if (confirmingClear) {
        ConfirmGoalClearDialog(
            onDismiss = { if (!pending) confirmingClear = false },
            onConfirm = {
                confirmingClear = false
                onClear()
            },
        )
    }
}

@Composable
private fun GoalAction(icon: ImageVector, contentDescription: String, enabled: Boolean = true, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier.size(28.dp).clip(CircleShape).clickable(role = Role.Button, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val tint = if (enabled) DshColors.labelTertiary else DshColors.labelTertiary.copy(alpha = 0.4f)
        DshIcon(icon, tint, Modifier.size(16.dp), contentDescription)
    }
}

@Composable
private fun EditGoalDialog(
    draft: String,
    onDraftChange: (String) -> Unit,
    maxRoundsDraft: String = "",
    onMaxRoundsDraftChange: (String) -> Unit = {},
    pending: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val maxRoundsValid = maxRoundsDraft.isBlank() || (maxRoundsDraft.toIntOrNull()?.let { it > 0 } == true)
    val canSave = draft.isNotBlank() && maxRoundsValid && !pending
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(330.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DshColors.bgLayer1)
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                .padding(18.dp),
        ) {
            Text("编辑目标", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 84.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DshColors.bgLayer3)
                    .border(1.dp, DshColors.borderL2, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    maxLines = 4,
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("最大轮次", color = DshColors.labelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DshColors.bgLayer3)
                    .border(1.dp, if (maxRoundsValid) DshColors.borderL2 else DshColors.error, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = maxRoundsDraft,
                    onValueChange = onMaxRoundsDraftChange,
                    singleLine = true,
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (maxRoundsValid) "留空则保持当前上限" else "请输入正整数",
                color = if (maxRoundsValid) DshColors.labelTertiary else DshColors.error,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (canSave) DshColors.buttonPrimaryFill else DshColors.bgLayer3)
                        .clickable(role = Role.Button, enabled = canSave, onClick = onConfirm)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("保存", color = DshColors.buttonPrimaryText, fontSize = 13.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}

@Composable
private fun ConfirmGoalClearDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(330.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DshColors.bgLayer1)
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                .padding(18.dp),
        ) {
            Text("清除目标", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text("确认清除当前目标？此操作会保留历史墓碑。", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DshColors.error)
                        .clickable(role = Role.Button, onClick = onConfirm)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("清除", color = Color.White, fontSize = 13.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}

@Composable
private fun InputBar(
    state: ChatUiState,
    isSending: Boolean = false,
    onDraftChange: (String) -> Unit,
    onAttachClick: () -> Unit,
    onPermissionClick: () -> Unit,
    onModelClick: () -> Unit,
    onSend: () -> Unit,
    hasPendingUploads: Boolean = false,
) {
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        ComposerCard(
            state = state,
            isSending = isSending,
            onDraftChange = onDraftChange,
            onAttachClick = onAttachClick,
            onPermissionClick = onPermissionClick,
            onModelClick = onModelClick,
            onSend = onSend,
            hasPendingUploads = hasPendingUploads,
        )
        if (state.projection != null) {
            StatsDock(
                projection = state.projection,
                modifier = Modifier.fillMaxWidth().height(26.dp).padding(top = 4.dp).padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun ComposerCard(
    state: ChatUiState,
    isSending: Boolean = false,
    onDraftChange: (String) -> Unit,
    onAttachClick: () -> Unit,
    onPermissionClick: () -> Unit,
    onModelClick: () -> Unit,
    onSend: () -> Unit,
    hasPendingUploads: Boolean = false,
) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(100.dp)
            .clip(shape)
            .background(DshColors.bubble)
            .border(0.5.dp, DshColors.borderL2, shape)
            .padding(top = 8.dp),
    ) {
        ComposerEditor(draft = state.draft, onDraftChange = onDraftChange, onSend = onSend)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(44.dp).padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(DshColors.bgLayer3).clickable(role = Role.Button, onClick = onAttachClick),
                contentAlignment = Alignment.Center,
            ) {
                DshIcon(DshIcons.plusOutlineMedium, DshColors.labelPrimary, Modifier.size(16.dp), "添加文件或调用指令")
            }
            Spacer(Modifier.width(8.dp))
            PermissionTrigger(state.permission, state.permissionMenuOpen, onPermissionClick)
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                ModelTrigger(state.selectedModel, state.modelMenuOpen, onModelClick)
            }
            Spacer(Modifier.width(16.dp))
            SendButton(enabled = state.canSend || isSending || hasPendingUploads, isSending = isSending, onClick = onSend)
        }
    }
}

@Composable
private fun ComposerEditor(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth().height(36.dp).padding(start = 14.dp, end = 8.dp, top = 4.dp),
    ) {
        if (draft.isEmpty()) {
            Text(
                text = SampleChat.INPUT_PLACEHOLDER,
                color = DshColors.labelCaption,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        BasicTextField(
            value = draft,
            onValueChange = onDraftChange,
            textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp),
            visualTransformation = MentionHighlightTransformation,
            cursorBrush = SolidColor(DshColors.accent),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private val MentionSessionHighlightRegex = Regex("""@\[[^\]\n]+\]\(dsh-session:[^\s)]+\)""")
private val MentionFileHighlightRegex = Regex("""@[A-Za-z0-9_./\\:-]+""")
private val MentionSlashHighlightRegex = Regex("""(?<![A-Za-z0-9])/[A-Za-z][A-Za-z0-9_-]*""")

private val MentionHighlightTransformation = VisualTransformation { text ->
    val styled = buildAnnotatedString {
        append(text)
        for (regex in listOf(MentionSessionHighlightRegex, MentionFileHighlightRegex, MentionSlashHighlightRegex)) {
            for (match in regex.findAll(text.text)) {
                addStyle(SpanStyle(color = DshColors.accent), match.range.first, match.range.last + 1)
            }
        }
    }
    TransformedText(styled, OffsetMapping.Identity)
}

@Composable
private fun PermissionTrigger(mode: PermissionMode, open: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .width(50.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DshIcon(
            permissionIconFor(mode),
            DshColors.labelSecondary,
            Modifier.size(16.dp),
            "访问模式，当前：${mode.label}",
        )
        Spacer(Modifier.width(4.dp))
        DshIcon(
            DshIcons.chevronDownOutlineRegular,
            DshColors.labelSecondary,
            Modifier.size(14.dp).graphicsLayer { rotationZ = if (open) 180f else 0f },
        )
    }
}

private fun permissionIconFor(mode: PermissionMode, regular: Boolean = false): ImageVector = when (mode) {
    PermissionMode.ReadOnly -> if (regular) DshPermissionIcons.readOnlyRegular else DshPermissionIcons.readOnlyMedium
    PermissionMode.WorkspaceWrite -> if (regular) DshPermissionIcons.workspaceWriteRegular else DshPermissionIcons.workspaceWriteMedium
    PermissionMode.FullAccess -> if (regular) DshPermissionIcons.fullAccessRegular else DshPermissionIcons.fullAccessMedium
    PermissionMode.AutoReview -> if (regular) DshPermissionIcons.autoReviewRegular else DshPermissionIcons.autoReviewMedium
}

@Composable
private fun ModelTrigger(selectedModel: String?, open: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .widthIn(min = 95.dp)
            .height(28.dp)
            .clip(shape)
            .then(if (open) Modifier.border(2.dp, DshColors.accent, shape) else Modifier)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = selectedModel ?: "请选择模型",
            color = DshColors.labelSecondary,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(3.dp))
        DshIcon(
            DshIcons.chevronDownOutlineRegular,
            DshColors.labelSecondary,
            Modifier.size(14.dp).graphicsLayer { rotationZ = if (open) 180f else 0f },
        )
    }
}

@Composable
private fun SendButton(enabled: Boolean, isSending: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(DshColors.accent)
            .clickable(role = Role.Button, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isSending) {
            Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(Color.White))
        } else {
            Icon(
                imageVector = SendArrowUp,
                contentDescription = "发送消息",
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private val SendArrowUp: ImageVector by lazy {
    ImageVector.Builder(
        name = "send-arrow-up",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f,
    ).apply {
        addPath(
            pathData = addPathNodes("M8 13V3M3.5 7.5L8 3l4.5 4.5"),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()
}

@Composable
private fun PermissionMenu(
    current: PermissionMode,
    modes: List<PermissionMode>,
    onSelect: (PermissionMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    var pendingFullAccess by remember { mutableStateOf(false) }
    var pendingAutoReview by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .width(144.dp)
            .clip(shape)
            .background(DshColors.menuOpaque)
            .border(0.5.dp, DshColors.borderL3, shape)
            .padding(4.dp),
    ) {
        modes.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .selectable(selected = mode == current, role = Role.RadioButton) {
                        if (mode == PermissionMode.FullAccess && current != PermissionMode.FullAccess) {
                            pendingFullAccess = true
                        } else if (mode == PermissionMode.AutoReview && current != PermissionMode.AutoReview) {
                            pendingAutoReview = true
                        } else {
                            onSelect(mode)
                        }
                    }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DshIcon(permissionIconFor(mode, regular = true), DshColors.labelPrimary, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = mode.label,
                    color = DshColors.labelPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.weight(1f),
                )
                if (mode == PermissionMode.AutoReview) {
                    Text("EXP", color = DshColors.accent, fontSize = 10.sp, lineHeight = 14.sp)
                    Spacer(Modifier.width(4.dp))
                }
                if (mode == current) {
                    DshIcon(CheckMark, DshColors.labelPrimary, Modifier.size(14.dp))
                }
            }
        }
    }
    if (pendingFullAccess) {
        FullAccessConfirmDialog(
            onDismiss = { pendingFullAccess = false },
            onConfirm = {
                pendingFullAccess = false
                onSelect(PermissionMode.FullAccess)
            },
        )
    }
    if (pendingAutoReview) {
        AutoReviewConfirmDialog(
            onDismiss = { pendingAutoReview = false },
            onConfirm = {
                pendingAutoReview = false
                onSelect(PermissionMode.AutoReview)
            },
        )
    }
}

@Composable
private fun ModelMenu(
    models: List<String>,
    current: String? = null,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .width(240.dp)
            .clip(shape)
            .background(DshColors.menuOpaque)
            .border(0.5.dp, DshColors.borderL3, shape)
            .padding(4.dp),
    ) {
        if (models.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = SampleChat.NO_MODELS,
                    color = DshColors.labelTertiary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            }
        } else {
            models.forEach { model ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .selectable(selected = model == current, role = Role.RadioButton) { onSelect(model) }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = model,
                        color = DshColors.labelPrimary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f),
                    )
                    if (model == current) {
                        DshIcon(CheckMark, DshColors.labelPrimary, Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

private val HOME_WORKSPACES = listOf(
    "erp",
    "llama · /home/llama/erp",
    "llama · /home/llama/cesi",
    "hermes · /home/pro/123",
    "llama · /home/llama/odoo-deploy",
    "ai-ctomall",
    "Ctomall",
    "默认工作区",
)

private data class ModeOption(val title: String, val description: String)

private val HOME_MODES = listOf(
    ModeOption("标准模式", "处理代码、文件和资料，适合大多数任务。Agent 会按需使用检索、编辑和终端等工具。"),
    ModeOption("聊天模式", "接近 DeepSeek 网页端的对话体验：按需联网搜索、阅读链接后作答。不读写文件，也不运行命令。"),
    ModeOption("PTC 模式", "包含标准模式的所有能力，更适合批量调用工具，并对结果进行筛选、整理、去重、统计或汇总的任务。"),
    ModeOption("极简模式", "Agent 使用终端和图片读取工具，并支持上下文压缩，适合测试和对比其基础表现。"),
    ModeOption("创造模式", "用对话定制 DSH：让 Agent 编写插件，添加新功能或界面；也能组合工具和提示词，创建自己的模式。"),
)

/** Workspace picker opened from the home hero row. Fixed overlay measured at [20,410,238.4,293.5]. */
@Composable
private fun WorkspaceMenu(
    current: String,
    onSelect: (String) -> Unit,
    workspaces: List<String> = HOME_WORKSPACES,
    onAddWorkspace: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val shape = RoundedCornerShape(16.dp)
    val filtered = workspaces.filter { it.contains(query, ignoreCase = true) }
    Column(
        modifier = modifier
            .width(238.4.dp)
            .height(293.5.dp)
            .clip(shape)
            .background(DshColors.menuOpaque)
            .border(0.5.dp, DshColors.borderL3, shape)
            .padding(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DshIcon(DshIcons.searchOutlineRegular, DshColors.labelSecondary, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        "搜索工作区",
                        color = DshColors.labelTertiary,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 15.sp, lineHeight = 20.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(DshColors.borderL2))
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())) {
            filtered.forEach { name ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .selectable(selected = name == current, role = Role.RadioButton) { onSelect(name) }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DshIcon(
                        if (name == current) DshIcons.folderOpenRegular else DshIcons.folderCloseRegular,
                        DshColors.labelPrimary,
                        Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = name,
                        color = DshColors.labelPrimary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (name == current) {
                        DshIcon(CheckMark, DshColors.labelPrimary, Modifier.size(14.dp))
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(0.5.dp).background(DshColors.borderL2))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onAddWorkspace)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DshIcon(DshIcons.plusOutlineRegular, DshColors.labelPrimary, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("添加工作区…", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
private fun AddWorkspaceDialog(
    path: String,
    onPathChange: (String) -> Unit,
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(330.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DshColors.bgLayer1)
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                .padding(18.dp),
        ) {
            Text("添加工作区", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text("输入宿主机器上已有目录的绝对路径", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DshColors.bgLayer3)
                    .border(1.dp, DshColors.borderL2, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (path.isEmpty()) {
                    Text("例如 F:\\project", color = DshColors.labelCaption, fontSize = 13.sp, lineHeight = 20.sp)
                }
                BasicTextField(
                    value = path,
                    onValueChange = onPathChange,
                    enabled = !busy,
                    singleLine = true,
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, enabled = !busy, onClick = onDismiss)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (busy || path.isBlank()) DshColors.bgLayer3 else DshColors.buttonPrimaryFill)
                        .clickable(role = Role.Button, enabled = !busy && path.isNotBlank(), onClick = onConfirm)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(if (busy) "添加中…" else "添加", color = DshColors.buttonPrimaryText, fontSize = 13.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}

/** Agent preset picker opened by the home "标准模式" selector. Measured 324×338. */
@Composable
private fun ModeMenu(
    current: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .width(324.dp)
            .height(338.dp)
            .clip(shape)
            .background(DshColors.menuOpaque)
            .border(0.5.dp, DshColors.borderL3, shape)
            .padding(4.dp),
    ) {
        HOME_MODES.forEach { option ->
            Row(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .selectable(selected = option.title == current, role = Role.RadioButton) { onSelect(option.title) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = option.title,
                        color = DshColors.labelPrimary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = option.description,
                        color = DshColors.labelSecondary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (option.title == current) {
                    DshIcon(CheckMark, DshColors.labelPrimary, Modifier.size(14.dp))
                }
            }
        }
    }
}

private fun sessionMarkdown(state: ChatUiState): String = buildString {
    appendLine("# ${state.title}")
    appendLine()
    for (item in state.timeline) {
        when (item) {
            is ChatTimelineItem.User -> {
                appendLine("**用户（${item.time}）**")
                appendLine()
                appendLine(item.text)
                appendLine()
            }
            is ChatTimelineItem.Assistant -> {
                appendLine("**助手**")
                appendLine()
                appendLine(item.text)
                appendLine()
            }
            is ChatTimelineItem.Error -> {
                appendLine("**${item.title}**")
                appendLine()
                appendLine(item.message)
                appendLine()
            }
            is ChatTimelineItem.ProcessDone -> appendLine("> ${item.label}")
            is ChatTimelineItem.ProcessSummary -> {
                appendLine()
                appendLine("> ${item.label}")
            }
            is ChatTimelineItem.Stopped -> appendLine("\n---")
        }
    }
}

/** Header "更多操作" menu: 173.9×191 at (204.1,43), 5 rows + two separators. */
@Composable
private fun ChatMoreMenu(state: ChatUiState, onDismiss: () -> Unit, onForkSession: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val exportContext = LocalContext.current
    val exportScope = rememberCoroutineScope()
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(173.9.dp)
            .height(225.dp)
            .clip(shape)
            .background(DshColors.menuOpaque)
            .border(0.5.dp, DshColors.borderL3, shape)
            .padding(4.dp),
    ) {
        MoreMenuRow("复制会话为 Markdown", DshIcons.copyOutlineRegular) {
            val markdown = sessionMarkdown(state)
            clipboard.setText(AnnotatedString(markdown))
            Log.i("DshClipboard", "copied session markdown chars=${markdown.length}")
            Toast.makeText(exportContext, "已复制会话 Markdown", Toast.LENGTH_SHORT).show()
            onDismiss()
        }
        MoreMenuRow("下载 Session 日志", Icons.Outlined.Download) {
            val records = state.historyRecords
            val sessionId = state.selectedSessionId.orEmpty()
            val safeId = sessionId.replace(Regex("[^A-Za-z0-9._-]"), "_").take(80).ifBlank { "local" }
            val fileName = "dsh-session-$safeId-${System.currentTimeMillis()}.json"
            exportScope.launch {
                val saved = withContext(Dispatchers.IO) {
                    try {
                        val events = JSONArray()
                        for (record in records) {
                            events.put(
                                JSONObject()
                                    .put("seq", record.seq)
                                    .put("time", record.time)
                                    .put("type", record.type)
                                    .put("data", record.data),
                            )
                        }
                        val root = JSONObject()
                            .put("sessionId", sessionId)
                            .put("title", state.title)
                            .put("exportedAt", System.currentTimeMillis())
                            .put("records", events)
                        val dir = exportContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: exportContext.filesDir
                        dir.mkdirs()
                        val file = File(dir, fileName)
                        file.writeText(root.toString())
                        file.absolutePath
                    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                        Log.w("DshExport", "session log export failed: ${t.javaClass.simpleName}: ${t.message}")
                        null
                    }
                }
                Log.i("DshExport", "session log saved: $saved records=${records.size}")
                Toast.makeText(
                    exportContext,
                    if (saved != null) "已导出 ${records.size} 条日志" else "导出 Session 日志失败",
                    Toast.LENGTH_SHORT,
                ).show()
            }
            onDismiss()
        }
        MoreMenuRow("复制 Session ID", DshIcons.copyOutlineRegular) {
            val sessionId = state.selectedSessionId ?: "session-${state.title.hashCode().toUInt()}"
            clipboard.setText(AnnotatedString(sessionId))
            Log.i("DshClipboard", "copied session id len=${sessionId.length}")
            Toast.makeText(exportContext, "已复制 Session ID", Toast.LENGTH_SHORT).show()
            onDismiss()
        }
        MoreMenuRow("创建分支会话", DshIcons.branchOutlineRegular) {
            onDismiss()
            onForkSession()
        }
        MoreMenuSeparator()
        MoreMenuRow("在应用中打开", Icons.Outlined.OpenInNew, trailingChevron = true) { onDismiss() }
        MoreMenuSeparator()
        MoreMenuRow("反馈", Icons.Outlined.Send) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/ctomall/dsh-web-native/issues"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                exportContext.startActivity(intent)
                Log.i("DshFeedback", "opened feedback page")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshFeedback", "open feedback failed: ${t.javaClass.simpleName}: ${t.message}")
                Toast.makeText(exportContext, "无法打开反馈页面", Toast.LENGTH_SHORT).show()
            }
            onDismiss()
        }
    }
}

@Composable
private fun MoreMenuRow(
    label: String,
    icon: ImageVector,
    trailingChevron: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DshColors.labelPrimary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = DshColors.labelPrimary,
            fontSize = 12.2.sp,
            lineHeight = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailingChevron) {
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = DshColors.labelTertiary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun MoreMenuSeparator() {
    Box(Modifier.fillMaxWidth().height(6.5.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(DshColors.borderL2))
    }
}

/** Sidebar account menu: 124×128, three 40px rows. */
@Composable
private fun AccountMenu(
    onSettings: () -> Unit,
    onLogin: () -> Unit,
    onDismiss: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(124.dp)
            .height(128.dp)
            .clip(shape)
            .background(DshColors.menuOpaque)
            .border(0.5.dp, DshColors.borderL3, shape)
            .padding(4.dp),
    ) {
        AccountMenuRow("设置", onSettings)
        AccountMenuRow("意见反馈", onDismiss)
        AccountMenuRow("登录", onLogin)
    }
}

@Composable
private fun AccountMenuRow(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(label, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

private val CheckMark: ImageVector by lazy {
    ImageVector.Builder(
        name = "check-mark",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f,
    ).apply {
        addPath(
            pathData = addPathNodes("M3.5 8.5L6.5 11.5L12.5 5"),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()
}

@Composable
private fun StatsDock(projection: DshProjectionSummary? = null, modifier: Modifier = Modifier) {
    if (projection == null) return
    val cycles = "${projection.turns} 轮 ${projection.steps} 步 · ${projection.tokensPerSecond} tok/s"
    val tokens = "${compactTokens(projection.totalTokens)} tok · 缓存命中 ${projection.cacheHitPercent}%"
    val contextPercent = projection.contextPercent
    ShrinkRow(
        gap = 12.dp,
        fixedCount = 1,
        modifier = modifier,
    ) {
        StatPill(DshIcons.gaugeOutlineRegular, cycles)
        StatPill(DshIcons.databaseOutlineRegular, tokens)
        StatPill(null, "$contextPercent%", ringProgress = contextPercent / 100f)
    }
}

/**
 * A single-line flex row that mirrors CSS `display:flex; flex-shrink:1`:
 * natural sizes are measured first, then scaled proportionally when the
 * content is wider than the available slot (the stats dock does exactly this
 * at a 390px viewport, truncating each pill's label with an ellipsis).
 */
@Composable
private fun ShrinkRow(
    gap: Dp,
    fixedCount: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val gapPx = gap.roundToPx()
        val count = measurables.size
        if (count == 0) return@Layout layout(constraints.minWidth, 0) {}

        val intrinsicHeight = if (constraints.hasBoundedHeight) constraints.maxHeight else 10000
        // Intrinsics give the natural flex-basis without measuring a node twice.
        val natural = measurables.map { it.maxIntrinsicWidth(intrinsicHeight).coerceAtLeast(0) }
        val naturalTotal = natural.sum() + gapPx * (count - 1)
        val maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else naturalTotal
        val widths = IntArray(count)

        if (naturalTotal <= maxWidth) {
            natural.forEachIndexed { index, width -> widths[index] = width }
        } else {
            // Trailing children (the context meter) are flex:none; only the
            // stats pills shrink, proportionally to their intrinsic widths.
            val fixed = (count - fixedCount).coerceIn(0, count)
            val flexibleCount = fixed
            val rigidTotal = (fixed until count).sumOf { natural[it] }
            val flexibleAvailable = (maxWidth - gapPx * (count - 1) - rigidTotal).coerceAtLeast(0)
            val naturalSum = (0 until fixed).sumOf { natural[it] }.coerceAtLeast(1)
            var used = 0
            for (index in 0 until flexibleCount) {
                val share = if (index == flexibleCount - 1) {
                    flexibleAvailable - used
                } else {
                    (natural[index].toLong() * flexibleAvailable / naturalSum).toInt()
                }
                widths[index] = share
                used += share
            }
            for (index in fixed until count) {
                widths[index] = natural[index]
            }
        }

        val placeables = measurables.mapIndexed { index, measurable ->
            measurable.measure(Constraints.fixedWidth(widths[index]))
        }
        val contentHeight = placeables.maxOfOrNull { it.height } ?: 0
        val height = contentHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
        val totalWidth = widths.sum() + gapPx * (count - 1)

        layout(maxWidth, height) {
            var x = ((maxWidth - totalWidth) / 2).coerceAtLeast(0)
            placeables.forEachIndexed { index, placeable ->
                placeable.placeRelative(x, (height - placeable.height) / 2)
                x += widths[index] + gapPx
            }
        }
    }
}

@Composable
private fun StatPill(icon: ImageVector?, text: String, ringProgress: Float? = null) {
    Row(
        modifier = Modifier.height(22.dp).clip(RoundedCornerShape(8.dp)).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            DshIcon(icon, DshColors.labelTertiary, Modifier.size(14.dp))
        } else if (ringProgress != null) {
            RingIndicator(ringProgress)
        }
        Text(
            text = text,
            color = DshColors.labelTertiary,
            fontSize = 12.sp,
            lineHeight = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RingIndicator(progress: Float) {
    Canvas(Modifier.size(12.dp)) {
        val stroke = 1.5.dp.toPx()
        drawArc(
            color = DshColors.labelTertiary.copy(alpha = 0.4f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = stroke),
        )
        drawArc(
            color = DshColors.labelTertiary,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}
