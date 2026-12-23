package dev.dsh.webnative.ui.settings

import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import dev.dsh.webnative.BuildConfig
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.dsh.webnative.ui.chat.ChatUiState
import dev.dsh.webnative.ui.common.FullAccessConfirmDialog
import dev.dsh.webnative.ui.icons.DshIcons
import dev.dsh.webnative.ui.theme.DshColors
import dev.dsh.webnative.ui.theme.DshThemePreference
import dev.dsh.webnative.data.DshApiClient
import dev.dsh.webnative.data.DshConnection
import dev.dsh.webnative.data.DshDeepseekImportLimits
import dev.dsh.webnative.data.DshDeviceInfo
import dev.dsh.webnative.data.DshWorkspaceClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private val SettingsBackground: Color get() = DshColors.bgLayer2
private val FieldBackground: Color get() = DshColors.bgLayer3
private val SelectedControl: Color get() = DshColors.selectedControl
private val SettingsBorder: Color get() = DshColors.borderL3

private data class SettingsTab(val label: String, val icon: ImageVector, val width: Dp)

private val SETTINGS_TABS = listOf(
    SettingsTab("通用设置", Icons.Outlined.Settings, 108.dp),
    SettingsTab("模型", DshIcons.databaseOutlineRegular, 108.dp),
    SettingsTab("Agent 预设", DshIcons.agentPresetOutlineRegular, 121.dp),
    SettingsTab("远程连接", DshIcons.apiOutlineRegular, 108.dp),
)

private const val PRESET_AGENT_PROMPT =
    "请帮我创建一个新的 Agent 预设模式：先了解当前 DSH 的 Agent 预设定义格式与可配置字段，" +
        "再向我确认名称、说明、系统提示词和工具范围，最后帮我保存为一个新的非默认预设。不要覆盖或删除现有预设。"

private data class DshSwitchBinding(val label: String, val ns: String, val field: String)

private data class DshOptionChoice(val value: String, val label: String)

private data class DshOptionBinding(
    val title: String,
    val ns: String,
    val field: String,
    val defaultValue: String,
    val choices: List<DshOptionChoice>,
)

private val REMOTE_SWITCHES = listOf(
    DshSwitchBinding("在使用官方模型 API 时上传 Session Log", "session-log-deepseek", "enabled"),
    DshSwitchBinding("启用新版文件预览", "ui-sidebar-documentpreview", "newFilePreview"),
    DshSwitchBinding("个性化推荐", "action-cards", "enabled"),
)

private const val DEEPSEEK_OFFICIAL_KEY_REF = "DEEPSEEK_OFFICIAL_API_KEY"

private val REMOTE_OPTIONS = listOf(
    DshOptionBinding(
        "会话默认权限", "permission", "defaultPreset", "workspace-write",
        listOf(
            DshOptionChoice("read-only", "仅可查看"),
            DshOptionChoice("workspace-write", "工作区内修改"),
            DshOptionChoice("danger-full-access", "完全权限"),
        ),
    ),
    DshOptionBinding(
        "工作步骤展示", "ui-chat", "transcriptView", "detailed",
        listOf(
            DshOptionChoice("compact", "紧凑"),
            DshOptionChoice("standard", "标准"),
            DshOptionChoice("detailed", "详细"),
            DshOptionChoice("verbose", "最详细"),
            DshOptionChoice("normal", "正常"),
            DshOptionChoice("expanded", "展开"),
        ),
    ),
    DshOptionBinding(
        "工作步骤收起时机", "ui-chat", "collapseTiming", "completion",
        listOf(DshOptionChoice("completion", "回答结束后"), DshOptionChoice("next-input", "下一次输入时")),
    ),
    DshOptionBinding(
        "收起后显示的回复", "ui-chat", "foldedReplies", "all",
        listOf(DshOptionChoice("all", "全部回复"), DshOptionChoice("final", "仅最终回复")),
    ),
    DshOptionBinding(
        "性能与用量", "ui-chat", "performanceUsage", "detailed",
        listOf(DshOptionChoice("compact", "简洁"), DshOptionChoice("detailed", "详细")),
    ),
    DshOptionBinding(
        "繁忙时的发送行为", "ui-conversation", "busyEnter", "queue",
        listOf(DshOptionChoice("queue", "排队发送"), DshOptionChoice("steer", "插队发送")),
    ),
)

private fun optionLabelFor(title: String, values: Map<String, String>): String {
    val binding = REMOTE_OPTIONS.firstOrNull { it.title == title } ?: return ""
    val value = values[title] ?: binding.defaultValue
    return binding.choices.firstOrNull { it.value == value }?.label ?: value
}

private fun optionsFor(title: String): List<DshOptionChoice> =
    REMOTE_OPTIONS.firstOrNull { it.title == title }?.choices.orEmpty()

/**
 * Settings dialog (通用设置, top of the page) measured from the live mobile
 * DOM at 390×844 (`docs/reference/measurements/settings-metrics.json`).
 * This is the first slice: header, tab strip, 常规 and the first 会话偏好 rows.
 */
@Composable
fun SettingsContent(
    state: ChatUiState,
    onStateChange: (ChatUiState) -> Unit,
    connectionUrl: String = "http://127.0.0.1:53999",
    connection: DshConnection? = null,
) {
    var appearance by remember { mutableStateOf("跟随系统") }
    var fontSize by remember { mutableStateOf(14) }
    var switches by remember {
        mutableStateOf(setOf("个性化推荐", "显示代码工作视图", "在使用官方模型 API 时上传 Session Log"))
    }
    var remoteNotice by remember { mutableStateOf<String?>(null) }
    var optionValues by remember {
        mutableStateOf(REMOTE_OPTIONS.associate { it.title to it.defaultValue })
    }
    var configDialogOpen by remember { mutableStateOf(false) }
    var configText by remember { mutableStateOf("") }
    var configError by remember { mutableStateOf<String?>(null) }
    var configLoading by remember { mutableStateOf(false) }
    var shortcutsDialogOpen by remember { mutableStateOf(false) }
    var fullAccessRiskDialogOpen by remember { mutableStateOf(false) }
    var importOpen by remember { mutableStateOf(false) }
    var importWorkspaces by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var importWorkspaceIndex by remember { mutableStateOf(0) }
    var importUri by remember { mutableStateOf<Uri?>(null) }
    var importFileName by remember { mutableStateOf("") }
    var importFileSize by remember { mutableStateOf(-1L) }
    var importLimits by remember { mutableStateOf<DshDeepseekImportLimits?>(null) }
    var importLoading by remember { mutableStateOf(false) }
    var importBusy by remember { mutableStateOf(false) }
    var importError by remember { mutableStateOf<String?>(null) }
    var importNotice by remember { mutableStateOf<String?>(null) }
    var importProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var importUploaded by remember { mutableStateOf(-1L) }
    var importAccountStage by remember { mutableStateOf<String?>(null) }
    var importDownloadReceived by remember { mutableStateOf(0L) }
    var importDownloadTotal by remember { mutableStateOf(-1L) }
    var importJob by remember { mutableStateOf<Job?>(null) }
    val importContext = LocalContext.current
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            var name = uri.lastPathSegment.orEmpty()
            var size = -1L
            try {
                importContext.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null,
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        name = cursor.getString(0) ?: name
                        if (!cursor.isNull(1)) size = cursor.getLong(1)
                    }
                }
            } catch (t: Throwable) {
                if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshImport", "query selected ZIP failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            importUri = uri
            importFileName = name
            importFileSize = size
            importError = null
            importNotice = null
            importProgress = null
            importUploaded = -1L
            importAccountStage = null
        }
    }
    LaunchedEffect(importOpen, connection) {
        if (!importOpen) return@LaunchedEffect
        importError = null
        importNotice = null
        importProgress = null
        importAccountStage = null
        if (connection == null) {
            importError = "未连接 DSH"
            return@LaunchedEffect
        }
        importLoading = true
        var workspaceClient: DshWorkspaceClient? = null
        try {
            importLimits = DshApiClient(connection).deepseekImportLimits()
            val client = DshWorkspaceClient(connection)
            workspaceClient = client
            client.connect()
            val baseline = withTimeout(6000) { client.baselines.receive() }
            val baselineValue = baseline.optJSONObject("value") ?: baseline
            val items = baselineValue.optJSONArray("items") ?: JSONArray()
            val rows = buildList {
                for (i in 0 until items.length()) {
                    val item = items.optJSONObject(i) ?: continue
                    val id = item.optString("workspaceId", "")
                    val title = item.optString("title", "").ifBlank { item.optString("path", "") }
                    if (id.isNotBlank() && title.isNotBlank()) add(id to title)
                }
            }
            importWorkspaces = rows
            importWorkspaceIndex = rows.indexOfFirst { it.second == state.selectedWorkspace }.coerceAtLeast(0)
            Log.i("DshImport", "limits maxUpload=${importLimits?.maxUploadBytes} maxSessions=${importLimits?.maxSessions} account=${importLimits?.account}; workspaces=${rows.size}")
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            importError = "读取导入选项失败：${t.message ?: t.javaClass.simpleName}"
            Log.w("DshImport", "load options failed: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            workspaceClient?.close()
            importLoading = false
        }
    }
    val settingsScope = rememberCoroutineScope()
    fun openSettingsDocument() {
        configDialogOpen = true
        configError = null
        configText = ""
        val conn = connection
        if (conn == null) {
            configError = "未连接 DSH"
            return
        }
        configLoading = true
        settingsScope.launch {
            try {
                val namespaces = DshApiClient(conn).settingsDescribe()
                val root = JSONObject()
                for (n in namespaces) {
                    root.put(n.ns, JSONObject().put("revision", n.revision).put("value", n.value))
                }
                configText = root.toString(2)
                configError = null
                Log.i("DshSettings", "settings document ok: namespaces=${namespaces.size} chars=${configText.length}")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                configError = t.message ?: "读取设置文档失败"
                Log.w("DshSettings", "settings document failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            configLoading = false
        }
    }
    fun changeOption(title: String, value: String) {
        val binding = REMOTE_OPTIONS.firstOrNull { it.title == title } ?: return
        val old = optionValues[title] ?: binding.defaultValue
        if (old == value) return
        if (connection == null) {
            optionValues = optionValues + (title to value)
            return
        }
        val conn = connection
        optionValues = optionValues + (title to value)
        settingsScope.launch {
            try {
                DshApiClient(conn).settingsUpdate(binding.ns, JSONObject().put(binding.field, value))
                remoteNotice = null
                Log.i("DshSettings", "settings/update ok: ${binding.ns}.${binding.field}=$value")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                optionValues = optionValues + (title to old)
                remoteNotice = "设置保存失败：${t.message ?: "未知错误"}"
                Log.w("DshSettings", "settings/update failed: ${binding.ns}: ${t.message}")
            }
        }
    }
    fun selectAppearance(label: String) {
        val pref = when (label) {
            "浅色" -> "light"
            "深色" -> "dark"
            else -> "system"
        }
        if (label == appearance) return
        val old = appearance
        val oldPref = DshThemePreference.preference
        appearance = label
        DshThemePreference.preference = pref
        if (connection == null) return
        val conn = connection
        settingsScope.launch {
            try {
                DshApiClient(conn).settingsUpdate("ui-theme", JSONObject().put("preference", pref))
                remoteNotice = null
                Log.i("DshSettings", "settings/update ok: ui-theme.preference=$pref")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                appearance = old
                DshThemePreference.preference = oldPref
                remoteNotice = "设置保存失败：${t.message ?: "未知错误"}"
                Log.w("DshSettings", "settings/update failed: ui-theme: ${t.message}")
            }
        }
    }
    fun changeFontSize(delta: Int) {
        val next = (fontSize + delta).coerceIn(10, 22)
        if (next == fontSize) return
        val old = fontSize
        fontSize = next
        if (connection == null) return
        val conn = connection
        settingsScope.launch {
            try {
                DshApiClient(conn).settingsUpdate("ui-theme", JSONObject().put("fontSize", next))
                remoteNotice = null
                Log.i("DshSettings", "settings/update ok: ui-theme.fontSize=$next")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                fontSize = old
                remoteNotice = "设置保存失败：${t.message ?: "未知错误"}"
                Log.w("DshSettings", "settings/update failed: ui-theme: ${t.message}")
            }
        }
    }
    fun toggleSwitch(key: String) {
        val wasOn = key in switches
        val binding = REMOTE_SWITCHES.firstOrNull { it.label == key }
        if (connection != null && binding != null) {
            val conn = connection
            switches = if (wasOn) switches - key else switches + key
            settingsScope.launch {
                try {
                    DshApiClient(conn).settingsUpdate(
                        binding.ns,
                        JSONObject().put(binding.field, !wasOn),
                    )
                    remoteNotice = null
                    Log.i("DshSettings", "settings/update ok: ${binding.ns}.${binding.field}=${!wasOn}")
                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                    switches = if (wasOn) switches + key else switches - key
                    remoteNotice = "设置保存失败：${t.message ?: "未知错误"}"
                    Log.w("DshSettings", "settings/update failed: ${binding.ns}: ${t.message}")
                }
            }
        } else {
            switches = if (wasOn) switches - key else switches + key
        }
    }
    LaunchedEffect(connection) {
        val conn = connection ?: return@LaunchedEffect
        try {
            val namespaces = DshApiClient(conn).settingsDescribe()
            var next = switches
            for (binding in REMOTE_SWITCHES) {
                val view = namespaces.firstOrNull { it.ns == binding.ns } ?: continue
                if (!view.value.has(binding.field)) continue
                next = if (view.value.optBoolean(binding.field)) next + binding.label else next - binding.label
            }
            switches = next
            var nextOptions = optionValues
            for (binding in REMOTE_OPTIONS) {
                val value = namespaces.firstOrNull { it.ns == binding.ns }?.value?.optString(binding.field)
                    ?: continue
                if (binding.choices.any { it.value == value }) nextOptions = nextOptions + (binding.title to value)
            }
            optionValues = nextOptions
            namespaces.firstOrNull { it.ns == "ui-theme" }?.value?.let { theme ->
                appearance = when (theme.optString("preference")) {
                    "light" -> "浅色"
                    "dark" -> "深色"
                    else -> "跟随系统"
                }
                DshThemePreference.preference = theme.optString("preference", "system")
                val size = theme.optInt("fontSize", 14)
                if (size in 10..22) fontSize = size
            }
            remoteNotice = null
            Log.i("DshSettings", "settings/describe ok: namespaces=${namespaces.size}")
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            remoteNotice = "读取设置失败：${t.message ?: "未知错误"}"
            Log.w("DshSettings", "settings/describe failed: ${t.message}")
        }
    }
    var tabIndex by remember { mutableStateOf(0) }
    val settingsScroll = rememberScrollState()
    val tabScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(tabIndex) { settingsScroll.scrollTo(0) }
    Box(Modifier.fillMaxSize().background(SettingsBackground)) {
        Column(Modifier.fillMaxSize()) {
            SettingsHeader(
                onClose = { onStateChange(state.openChat()) },
                onOpenConfig = { openSettingsDocument() },
            )
            SettingsTabStrip(
                selectedIndex = tabIndex,
                scrollState = tabScroll,
                onSelect = {
                    tabIndex = it
                    scope.launch { tabScroll.scrollTo(0) }
                },
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(settingsScroll)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                when (tabIndex) {
                    0 -> Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text(
                            "通用设置",
                            color = DshColors.labelPrimary,
                            fontSize = 18.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        if (remoteNotice != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(remoteNotice.orEmpty(), color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        Spacer(Modifier.height(24.dp))
                        SettingsSectionTitle("常规")
                        Spacer(Modifier.height(10.dp))
                        GeneralSettingsCard(
                            appearance = appearance,
                            onAppearance = { selectAppearance(it) },
                            fontSize = fontSize,
                            onFontSizeChange = { changeFontSize(it) },
                        )
                        Spacer(Modifier.height(28.dp))
                        SettingsSectionTitle("会话偏好")
                        Spacer(Modifier.height(10.dp))
                        PreferencesCard(switches, ::toggleSwitch, optionValues) { title, value ->
                            if (title == "会话默认权限" && value == "danger-full-access" &&
                                optionValues[title] != value
                            ) {
                                fullAccessRiskDialogOpen = true
                            } else {
                                changeOption(title, value)
                            }
                        }
                        Spacer(Modifier.height(28.dp))
                        SettingsSectionTitle("交互与快捷键")
                        Spacer(Modifier.height(10.dp))
                        InteractionSettingsCard(optionValues, ::changeOption, onShortcuts = { shortcutsDialogOpen = true })
                        Spacer(Modifier.height(28.dp))
                        SettingsSectionTitle("数据管理")
                        Spacer(Modifier.height(10.dp))
                        DataManagementCard(switches, ::toggleSwitch, onImport = {
                            importUri = null
                            importFileName = ""
                            importFileSize = -1L
                            importError = null
                            importNotice = null
            importProgress = null
            importUploaded = -1L
            importAccountStage = null
            importDownloadReceived = 0L
            importDownloadTotal = -1L
            importOpen = true
                        })
                        Spacer(Modifier.height(28.dp))
                        SettingsSectionTitle("版本与更新")
                        Spacer(Modifier.height(10.dp))
                        VersionCard()
                    }
                    1 -> ModelsSettingsTab(connection, onOpenConfig = { openSettingsDocument() })
                    2 -> AgentPresetsTab(
                        connection,
                        onAskAgent = { prompt -> onStateChange(state.withDraft(prompt).openHome()) },
                    )
                    3 -> RemoteSettingsTab(connectionUrl, connection)
                    else -> {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "${SETTINGS_TABS[tabIndex].label} 设置尚未实现",
                            color = DshColors.labelTertiary,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                        )
                    }
                }
            }
        }
    }
    if (fullAccessRiskDialogOpen) {
        FullAccessConfirmDialog(
            onDismiss = { fullAccessRiskDialogOpen = false },
            onConfirm = {
                fullAccessRiskDialogOpen = false
                changeOption("会话默认权限", "danger-full-access")
            },
        )
    }
    if (shortcutsDialogOpen) {
        Dialog(onDismissRequest = { shortcutsDialogOpen = false }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .heightIn(max = 580.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Text(
                    "快捷键与输入操作",
                    color = DshColors.labelPrimary,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    ShortcutHelpRow("聊天发送", "在聊天输入框按软键盘的「发送」提交当前消息；空输入不会发送。")
                    ShortcutHelpRow("终端快捷键栏", "Esc、Tab、Ctrl、方向键、Home/End、PgUp/PgDn、Ins/Del、Shift+Tab、Ctrl+Space、F1–F12 会向终端发送对应 xterm 序列。")
                    ShortcutHelpRow("Ctrl 粘滞键", "点 Ctrl 后为下一次按键加 Ctrl（5 秒内有效，失焦或再次点按取消）；Ctrl+方向键、Ctrl+Space 有专用键。")
                    ShortcutHelpRow("终端提交", "在终端输入框按软键盘的「发送」提交命令；终端页面右上 × 关闭当前终端标签。")
                    ShortcutHelpRow("插件安装", "安装对话框可填 Registry 与逗号/换行分隔的 approvedBuilds 包名；可选开关保存精确版本（saveExact）。")
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "应用内快捷键暂时固定为以上操作，自定义录键编辑尚未接入。",
                    color = DshColors.labelTertiary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FieldBackground)
                            .clickable { shortcutsDialogOpen = false }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("关闭", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                }
            }
        }
    }
    fun startAccountImport(ws: Pair<String, String>) {
        if (importBusy) return
        val conn = connection ?: return
        importBusy = true
        importError = null
        importNotice = null
        importProgress = null
        importUploaded = -1L
        importAccountStage = "requesting"
        importDownloadReceived = 0L
        importDownloadTotal = -1L
        Log.i("DshImport", "account import start workspace=${ws.first}")
        importJob = settingsScope.launch {
            try {
                val outcome = DshApiClient(conn).deepseekImportAccount(
                    ws.first,
                    onExportState = { state -> importAccountStage = state },
                    onDownload = { received, total ->
                        importAccountStage = "download"
                        importDownloadReceived = received
                        importDownloadTotal = total ?: -1L
                    },
                    onProgress = { done, total -> importProgress = done to total },
                )
                if (outcome.ok) {
                    val refreshed = try {
                        val latest = DshApiClient(conn).listSessions()
                        onStateChange(state.adoptSessionList(latest, state.selectedSessionId))
                        Log.i("DshImport", "session/list refreshed after account import: ${latest.size}")
                        true
                    } catch (t: Throwable) {
                        if (t is kotlinx.coroutines.CancellationException) { throw t }
                        Log.w("DshImport", "session/list refresh after account import failed: ${t.javaClass.simpleName}: ${t.message}")
                        false
                    }
                    importNotice = buildString {
                        append("已从 DeepSeek 账号导入 ${outcome.sessionIds.size} 个会话")
                        if (outcome.conversationCount > 0) append("（共 ${outcome.conversationCount} 个）")
                        if (outcome.omittedByLimit > 0) append("，超上限 ${outcome.omittedByLimit}")
                        if (outcome.skippedCount > 0) append("，跳过 ${outcome.skippedCount}")
                        outcome.workspacePath?.let { append(" → $it") }
                        append(if (refreshed) "。会话列表已自动刷新。" else "。刷新会话列表失败，返回聊天后重新打开侧栏可重试。")
                    }
                    Log.i("DshImport", "account import ok sessions=${outcome.sessionIds.size}")
                } else {
                    importError = when (outcome.errorReason) {
                        "signed-out" -> "DeepSeek 账号未登录、登录已失效，或 Host 未挂载账号服务。请先在 Host 的账号设置中登录后重试。"
                        "no-chat-account" -> "该 DeepSeek 账号没有可导入的聊天记录。"
                        "export-timeout" -> "DeepSeek 导出等待超时，请稍后重试。"
                        else -> "导入失败：${outcome.errorMessage ?: "未知错误"}"
                    }
                    Log.w("DshImport", "account import failed: ${outcome.errorReason} ${outcome.errorMessage}")
                }
            } catch (t: Throwable) {
                if (t is kotlinx.coroutines.CancellationException) { throw t }
                importError = "账号导入失败：${t.message ?: t.javaClass.simpleName}"
                Log.w("DshImport", "account import threw ${t.javaClass.simpleName}: ${t.message}")
            } finally {
                importBusy = false
                importAccountStage = null
                importJob = null
            }
        }
    }
    if (importOpen) {
        val selectedWorkspace = importWorkspaces.getOrNull(importWorkspaceIndex)
        val exceedsLimit = importFileSize >= 0 && importLimits != null &&
            importFileSize > importLimits!!.maxUploadBytes
        val canImport = !importBusy && !importLoading && importUri != null &&
            selectedWorkspace != null && !exceedsLimit && connection != null
        val accountAvailable = importLimits?.account == true
        val canAccountImport = accountAvailable && !importBusy && !importLoading &&
            selectedWorkspace != null && connection != null
        Dialog(onDismissRequest = {
            if (importBusy) {
                importNotice = "已取消导入。"
                importJob?.cancel()
            } else {
                importOpen = false
            }
        }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .heightIn(max = 580.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    "导入 DeepSeek 会话",
                    color = DshColors.labelPrimary,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                if (importLoading) {
                    Text("正在读取 Host 导入选项…", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                } else {
                    importLimits?.let { limits ->
                        Text(
                            "Host 上限：单个 ZIP 最多 ${limits.maxUploadBytes} 字节，一次最多 ${limits.maxSessions} 个会话。",
                            color = DshColors.labelTertiary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("导入到", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    if (selectedWorkspace != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DshColors.bgLayer2)
                                .clickable(role = Role.Button, enabled = !importBusy && importWorkspaces.size > 1) {
                                    importWorkspaceIndex = (importWorkspaceIndex + 1) % importWorkspaces.size
                                }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                selectedWorkspace.second,
                                color = DshColors.labelPrimary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (importWorkspaces.size > 1) {
                                Text("切换", color = DshColors.accent, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                        }
                    } else {
                        Text("没有可用工作区", color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    if (accountAvailable) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (canAccountImport) DshColors.accent else DshColors.bgLayer3)
                                .clickable(role = Role.Button, enabled = canAccountImport) {
                                    selectedWorkspace?.let(::startAccountImport)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "从 DeepSeek 账号导入",
                                color = if (canAccountImport) DshColors.buttonPrimaryText else DshColors.labelTertiary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "或上传从 DeepSeek 官网导出的 ZIP 文件",
                            color = DshColors.labelTertiary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, enabled = !importBusy) { importPicker.launch(arrayOf("*/*")) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (importUri == null) "选择 ZIP 文件" else "重新选择 ZIP 文件",
                            color = DshColors.labelPrimary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                        )
                    }
                    if (importFileName.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            importFileName + if (importFileSize >= 0) " · ${importFileSize} 字节" else "",
                            color = DshColors.labelSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    if (exceedsLimit) {
                        Spacer(Modifier.height(4.dp))
                        Text("文件超过 Host 上限，未上传。", color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                    if (importBusy) {
                        Spacer(Modifier.height(6.dp))
                        val uploaded = importUploaded.coerceAtLeast(0L)
                        val sessionProgress = importProgress
                        val accountStage = importAccountStage
                        val statusText = when {
                            sessionProgress != null -> "正在导入 ${sessionProgress.first}/${sessionProgress.second}"
                            accountStage == "requesting" -> "正在向 DeepSeek 请求导出聊天记录…"
                            accountStage == "waiting" -> "等待 DeepSeek 生成导出 ZIP…"
                            accountStage == "download" -> {
                                val total = importDownloadTotal
                                if (total > 0) {
                                    val tenths = (importDownloadReceived * 1000 / total).coerceIn(0, 1000)
                                    "正在下载 DeepSeek 导出 ZIP… ${tenths / 10}.${tenths % 10}%（${importDownloadReceived}/$total 字节）"
                                } else {
                                    "正在下载 DeepSeek 导出 ZIP… 已接收 ${importDownloadReceived} 字节"
                                }
                            }
                            importFileSize > 0 && uploaded >= importFileSize -> "ZIP 已上传，等待 Host 处理…"
                            importFileSize > 0 -> {
                                val tenths = (uploaded * 1000 / importFileSize).coerceIn(0, 1000)
                                "正在上传 ZIP… ${tenths / 10}.${tenths % 10}%（$uploaded/$importFileSize 字节）"
                            }
                            uploaded > 0 -> "正在上传 ZIP… 已发送 $uploaded 字节"
                            else -> "上传并导入中，请保持此对话框打开…"
                        }
                        Text(statusText, color = DshColors.labelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                        val fraction = when {
                            sessionProgress != null -> if (sessionProgress.second > 0) {
                                (sessionProgress.first.toFloat() / sessionProgress.second).coerceIn(0f, 1f)
                            } else null
                            accountStage == "download" && importDownloadTotal > 0 ->
                                (importDownloadReceived.toFloat() / importDownloadTotal).coerceIn(0f, 1f)
                            importFileSize > 0 -> (uploaded.toFloat() / importFileSize).coerceIn(0f, 1f)
                            else -> null
                        }
                        if (fraction != null) {
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                color = DshColors.accent,
                                trackColor = DshColors.borderL3,
                            )
                        }
                    }
                    importError?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                    importNotice?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = DshColors.accent, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DshColors.bgLayer2)
                                .clickable(role = Role.Button) {
                                    if (importBusy) {
                                        importNotice = "已取消导入。"
                                        importJob?.cancel()
                                    } else {
                                        importOpen = false
                                    }
                                }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (importBusy) "取消导入" else "关闭", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (canImport) DshColors.accent else DshColors.bgLayer3)
                                .clickable(role = Role.Button, enabled = canImport) {
                                    val uri = importUri ?: return@clickable
                                    val ws = selectedWorkspace ?: return@clickable
                                    val conn = connection ?: return@clickable
                                    importBusy = true
                                    importError = null
                                    importNotice = null
                                    importProgress = null
                                    importUploaded = 0L
                                    importAccountStage = null
                                    Log.i("DshImport", "archive upload start workspace=${ws.first} file=$importFileName bytes=$importFileSize")
                                    importJob = settingsScope.launch {
                                        try {
                                            val outcome = importContext.contentResolver.openInputStream(uri)?.use { input ->
                                                DshApiClient(conn).deepseekImportArchive(
                                                    ws.first, input, importFileSize,
                                                    onUpload = { sent, total ->
                                                        importUploaded = sent
                                                        if (total > 0 && sent >= total) {
                                                            Log.i("DshImport", "upload progress reported $sent/$total bytes")
                                                        }
                                                    },
                                                    onProgress = { done, total -> importProgress = done to total },
                                                )
                                            } ?: error("无法读取所选文件")
                                            if (outcome.ok) {
                                                val refreshed = try {
                                                    val latest = DshApiClient(conn).listSessions()
                                                    onStateChange(state.adoptSessionList(latest, state.selectedSessionId))
                                                    Log.i("DshImport", "session/list refreshed after import: ${latest.size}")
                                                    true
                                                } catch (t: Throwable) {
                                                    if (t is kotlinx.coroutines.CancellationException) { throw t }
                                                    Log.w("DshImport", "session/list refresh after import failed: ${t.javaClass.simpleName}: ${t.message}")
                                                    false
                                                }
                                                importNotice = buildString {
                                                    append("导入完成：${outcome.sessionIds.size} 个会话")
                                                    if (outcome.conversationCount > 0) append("（共 ${outcome.conversationCount} 个）")
                                                    if (outcome.omittedByLimit > 0) append("，超上限 ${outcome.omittedByLimit}")
                                                    if (outcome.skippedCount > 0) append("，跳过 ${outcome.skippedCount}")
                                                    outcome.workspacePath?.let { append(" → $it") }
                                                    append(if (refreshed) "。会话列表已自动刷新。" else "。刷新会话列表失败，返回聊天后重新打开侧栏可重试。")
                                                }
                                                Log.i("DshImport", "archive ok sessions=${outcome.sessionIds.size} skipped=${outcome.skippedCount} omitted=${outcome.omittedByLimit}")
                                            } else {
                                                importError = "导入失败：${outcome.errorMessage ?: "未知错误"}"
                                                Log.w("DshImport", "archive failed: ${outcome.errorMessage}")
                                            }
                                        } catch (t: Throwable) {
                                            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            importError = "导入失败：${t.message ?: t.javaClass.simpleName}"
                                            Log.w("DshImport", "archive threw ${t.javaClass.simpleName}: ${t.message}")
                                        } finally {
                                            importBusy = false
                                            importJob = null
                                        }
                                    }
                                }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("导入", color = if (canImport) DshColors.buttonPrimaryText else DshColors.labelTertiary, fontSize = 14.sp, lineHeight = 22.sp)
                        }
                    }
                }
            }
        }
    }
    if (configDialogOpen) {
        Dialog(onDismissRequest = { configDialogOpen = false }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .heightIn(max = 580.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "配置文件",
                        color = DshColors.labelPrimary,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { configDialogOpen = false },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            DshIcons.plusOutlineMedium,
                            contentDescription = "关闭配置文件",
                            tint = DshColors.labelPrimary,
                            modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = 45f },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("settings/describe 当前值（只读）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 430.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DshColors.bgLayer2)
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp),
                ) {
                    when {
                        configLoading -> Text("读取中…", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                        configError != null -> Text(
                            "读取失败：$configError",
                            color = DshColors.error,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                        else -> Text(
                            configText,
                            color = DshColors.labelSecondary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHeader(onClose: () -> Unit, onOpenConfig: () -> Unit = {}) {
    Box(Modifier.fillMaxWidth().height(48.dp)) {
        Text(
            "设置",
            color = DshColors.labelPrimary,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 16.dp, top = 22.dp),
        )
        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 20.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(28.dp)
                    .widthIn(min = 94.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onOpenConfig)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "打开配置文件",
                    color = DshColors.labelPrimary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    DshIcons.plusOutlineMedium,
                    contentDescription = "关闭",
                    tint = DshColors.labelPrimary,
                    modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = 45f },
                )
            }
        }
    }
}

@Composable
private fun SettingsTabStrip(selectedIndex: Int, scrollState: ScrollState, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .horizontalScroll(scrollState)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SETTINGS_TABS.forEachIndexed { index, tab ->
            Box(
                modifier = Modifier
                    .widthIn(min = tab.width)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (index == selectedIndex) SelectedControl else Color.Transparent)
                    .selectable(selected = index == selectedIndex, role = Role.Tab) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(tab.icon, contentDescription = null, tint = DshColors.labelPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tab.label, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text,
        color = DshColors.labelPrimary,
        fontSize = 13.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun GeneralSettingsCard(
    appearance: String,
    onAppearance: (String) -> Unit,
    fontSize: Int,
    onFontSizeChange: (Int) -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    var languageDialog by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SettingsBorder, shape),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("语言", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
            SettingsDropdown("中文", 82.dp, onClick = { languageDialog = true })
        }
        SettingsDivider()
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
            Text("外观", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppearanceOption("浅色", Icons.Outlined.WbSunny, appearance == "浅色") { onAppearance("浅色") }
                AppearanceOption("深色", Icons.Outlined.DarkMode, appearance == "深色") { onAppearance("深色") }
                AppearanceOption("跟随系统", Icons.Outlined.Computer, appearance == "跟随系统") { onAppearance("跟随系统") }
            }
        }
        SettingsDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("字号大小", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(4.dp))
                Text("仅影响会话内容的字号", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                FontSizeStepper(fontSize, onFontSizeChange)
                Spacer(Modifier.width(8.dp))
                Text("px", color = DshColors.labelSecondary, fontSize = 14.sp, lineHeight = 22.sp)
                Spacer(Modifier.width(8.dp))
                Icon(
                    DshIcons.chevronDownOutlineRegular,
                    contentDescription = "更多字体设置",
                    tint = DshColors.labelSecondary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
    if (languageDialog) {
        Dialog(onDismissRequest = { languageDialog = false }) {
            Column(
                modifier = Modifier
                    .width(320.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Text("界面语言", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "当前版本仅提供中文界面，英文或其他语言切换尚未接入。修改 Host 的界面语言不会翻译本应用的这些内置文案。",
                    color = DshColors.labelSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DshColors.bgLayer2)
                            .clickable { languageDialog = false }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("知道了", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(DshColors.borderL2))
}

@Composable
private fun SettingsDropdown(label: String, width: Dp, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .widthIn(min = width)
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(FieldBackground)
            .clickable(role = Role.DropdownList, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Icon(
            DshIcons.chevronDownOutlineRegular,
            contentDescription = null,
            tint = DshColors.labelSecondary,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun AppearanceOption(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(shape)
            .background(if (selected) SelectedControl else FieldBackground)
            .then(if (selected) Modifier.border(1.dp, DshColors.labelTertiary, shape) else Modifier)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = DshColors.labelPrimary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun FontSizeStepper(fontSize: Int, onFontSizeChange: (Int) -> Unit) {
    Box(
        modifier = Modifier.widthIn(min = 72.dp).height(36.dp).clip(RoundedCornerShape(12.dp)).background(FieldBackground),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(16.dp))
            Text(fontSize.toString(), color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.widthIn(min = 20.dp), textAlign = TextAlign.Center)
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Box(
                    Modifier.size(18.dp, 12.dp).clickable(role = Role.Button, enabled = fontSize < 22) { onFontSizeChange(1) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        DshIcons.chevronDownOutlineRegular,
                        contentDescription = "增大字号",
                        tint = DshColors.labelPrimary,
                        modifier = Modifier.size(10.dp).graphicsLayer { rotationZ = 180f },
                    )
                }
                Box(
                    Modifier.size(18.dp, 12.dp).clickable(role = Role.Button, enabled = fontSize > 10) { onFontSizeChange(-1) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        DshIcons.chevronDownOutlineRegular,
                        contentDescription = "减小字号",
                        tint = DshColors.labelPrimary,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferencesCard(
    switches: Set<String>,
    onToggle: (String) -> Unit,
    optionValues: Map<String, String>,
    onOptionChange: (String, String) -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SettingsBorder, shape),
    ) {
        PreferenceRow(
            "会话默认权限",
            "选择新会话的默认权限模式",
            optionLabelFor("会话默认权限", optionValues),
            138.dp,
            optionsFor("会话默认权限"),
            { onOptionChange("会话默认权限", it) },
        )
        SettingsDivider()
        PreferenceRow(
            "工作步骤展示",
            "选择希望看到多少工具调用细节",
            optionLabelFor("工作步骤展示", optionValues),
            82.dp,
            optionsFor("工作步骤展示"),
            { onOptionChange("工作步骤展示", it) },
        )
        SettingsDivider()
        PreferenceRow(
            "工作步骤收起时机",
            "选择何时自动收起工作步骤",
            optionLabelFor("工作步骤收起时机", optionValues),
            124.dp,
            optionsFor("工作步骤收起时机"),
            { onOptionChange("工作步骤收起时机", it) },
        )
        SettingsDivider()
        PreferenceRow(
            "收起后显示的回复",
            "工作步骤收起后，保留哪些助手回复",
            optionLabelFor("收起后显示的回复", optionValues),
            110.dp,
            optionsFor("收起后显示的回复"),
            { onOptionChange("收起后显示的回复", it) },
        )
        SettingsDivider()
        SwitchPreferenceRow(
            title = "个性化推荐",
            description = "针对你对 DSH 的个性化需求，在回答下方展示推荐卡片",
            checked = "个性化推荐" in switches,
            onClick = { onToggle("个性化推荐") },
        )
        SettingsDivider()
        SwitchPreferenceRow(
            title = "显示代码工作视图",
            description = "开启后，显示轨迹、本轮代码差异，可选择完整的 Agent 预设切换",
            checked = "显示代码工作视图" in switches,
            onClick = { onToggle("显示代码工作视图") },
        )
        SettingsDivider()
        PreferenceRow(
            "性能与用量",
            "选择性能与用量信息展示的详细程度",
            optionLabelFor("性能与用量", optionValues),
            82.dp,
            optionsFor("性能与用量"),
            { onOptionChange("性能与用量", it) },
        )
        SettingsDivider()
        SwitchPreferenceRow(
            title = "启用新版文件预览",
            description = null,
            checked = "启用新版文件预览" in switches,
            onClick = { onToggle("启用新版文件预览") },
        )
    }
}

@Composable
private fun PreferenceRow(
    title: String,
    description: String,
    value: String,
    valueWidth: Dp,
    options: List<DshOptionChoice>? = null,
    onOptionSelect: ((String) -> Unit)? = null,
    infoTitle: String? = null,
    infoMessage: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(2.dp))
            Text(description, color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
        }
        if (options != null && onOptionSelect != null) {
            var expanded by remember { mutableStateOf(false) }
            Box {
                SettingsDropdown(value, valueWidth, onClick = { expanded = true })
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    containerColor = DshColors.menuOpaque,
                ) {
                    options.forEach { choice ->
                        DropdownMenuItem(
                            text = { Text(choice.label, color = DshColors.labelPrimary, fontSize = 13.sp) },
                            modifier = Modifier.semantics { selected = choice.label == value },
                            onClick = {
                                expanded = false
                                onOptionSelect(choice.value)
                            },
                        )
                    }
                }
            }
        } else {
            var infoOpen by remember { mutableStateOf(false) }
            Box {
                SettingsDropdown(value, valueWidth, onClick = { if (infoMessage != null) infoOpen = true })
                if (infoOpen && infoMessage != null) {
                    Dialog(onDismissRequest = { infoOpen = false }) {
                        Column(
                            modifier = Modifier
                                .width(310.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(DshColors.bgLayer1)
                                .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                                .padding(16.dp),
                        ) {
                            Text(infoTitle.orEmpty(), color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(8.dp))
                            Text(infoMessage, color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                Box(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DshColors.bgLayer2)
                                        .clickable { infoOpen = false }
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("知道了", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchPreferenceRow(title: String, description: String?, checked: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch) { onClick() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
            if (description != null) {
                Spacer(Modifier.height(2.dp))
                Text(description, color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        SettingsSwitch(checked)
    }
}

@Composable
private fun SettingsSwitch(checked: Boolean) {
    Box(
        modifier = Modifier
            .width(36.dp)
            .height(20.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (checked) DshColors.buttonPrimaryFill else DshColors.borderL3),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .padding(2.dp)
                .size(16.dp)
                .clip(CircleShape)
            .background(if (checked) DshColors.buttonPrimaryText else DshColors.switchThumb),
        )
    }
}

@Composable
private fun InteractionSettingsCard(
    optionValues: Map<String, String>,
    onOptionChange: (String, String) -> Unit,
    onShortcuts: () -> Unit = {},
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SettingsBorder, shape),
    ) {
        PreferenceRow(
            "繁忙时的发送行为",
            "智能体运行时 Enter 键和发送按钮的行为；Cmd/Ctrl+Enter 使用另一行为",
            optionLabelFor("繁忙时的发送行为", optionValues),
            110.dp,
            optionsFor("繁忙时的发送行为"),
            { onOptionChange("繁忙时的发送行为", it) },
        )
        SettingsDivider()
        ActionPreferenceRow(
            "快捷键",
            "查看和编辑当前可用的快捷键和输入操作",
            "编辑快捷键",
            98.dp,
            onClick = onShortcuts,
        )
    }
}

@Composable
private fun DataManagementCard(switches: Set<String>, onToggle: (String) -> Unit, onImport: () -> Unit = {}) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SettingsBorder, shape),
    ) {
        SwitchPreferenceRow(
            title = "在使用官方模型 API 时上传 Session Log",
            description = "帮助改进 DeepSeek 模型与产品",
            checked = "在使用官方模型 API 时上传 Session Log" in switches,
            onClick = { onToggle("在使用官方模型 API 时上传 Session Log") },
        )
        SettingsDivider()
        ActionPreferenceRow(
            "导入 DeepSeek 会话",
            "从 DeepSeek 账号或官网导出的 ZIP 文件导入聊天记录，在 DeepSeek Harness 中继续对话",
            "导入",
            58.dp,
            onClick = onImport,
        )
    }
}

@Composable
private fun ActionPreferenceRow(title: String, description: String, action: String, actionWidth: Dp, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(2.dp))
            Text(description, color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .width(actionWidth)
                .height(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(FieldBackground)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(action, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, maxLines = 1)
        }
    }
}

@Composable
private fun ShortcutHelpRow(title: String, description: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Text(title, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(description, color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun VersionCard() {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SettingsBorder, shape)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Text(
            "当前版本：v${BuildConfig.VERSION_NAME}（${BuildConfig.VERSION_CODE}）",
            color = DshColors.labelPrimary,
            fontSize = 14.sp,
            lineHeight = 22.sp,
        )
    }
}

@Composable
private fun ModelsSettingsTab(connection: DshConnection?, onOpenConfig: () -> Unit = {}) {
    var apiKey by remember { mutableStateOf("") }
    var configured by remember { mutableStateOf<Boolean?>(null) }
    var saving by remember { mutableStateOf(false) }
    var apiKeyNotice by remember { mutableStateOf<String?>(null) }
    var modelIds by remember { mutableStateOf(listOf("deepseek-flash", "deepseek-v4-pro")) }
    var modelNotice by remember { mutableStateOf<String?>(null) }
    var modelBusy by remember { mutableStateOf(false) }
    var addModelOpen by remember { mutableStateOf(false) }
    var addModelId by remember { mutableStateOf("") }
    var addModelName by remember { mutableStateOf("") }
    var addModelNotice by remember { mutableStateOf<String?>(null) }
    var addModelBusy by remember { mutableStateOf(false) }
    val credentialScope = rememberCoroutineScope()
    LaunchedEffect(connection) {
        val conn = connection ?: return@LaunchedEffect
        try {
            val info = DshApiClient(conn).credentialsDescribe(listOf(DEEPSEEK_OFFICIAL_KEY_REF))
                .get(DEEPSEEK_OFFICIAL_KEY_REF)
            configured = info?.configured ?: false
            Log.i("DshSettings", "credentials/describe ok: $DEEPSEEK_OFFICIAL_KEY_REF configured=$configured")
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            apiKeyNotice = "读取 API 密钥状态失败：${t.message ?: "未知错误"}"
            Log.w("DshSettings", "credentials/describe failed: ${t.message}")
        }
    }
    LaunchedEffect(connection) {
        val conn = connection ?: return@LaunchedEffect
        try {
            val ns = DshApiClient(conn).settingsDescribe().firstOrNull { it.ns == "llm-deepseek" }
            val arr = ns?.value?.optJSONArray("models")
            if (arr != null) {
                val ids = (0 until arr.length()).mapNotNull { i ->
                    arr.optJSONObject(i)?.optString("id")?.takeIf { it.isNotBlank() }
                }
                if (ids.isNotEmpty()) modelIds = ids
                Log.i("DshSettings", "llm-deepseek models loaded: ${ids.joinToString(",")}")
            }
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshSettings", "llm-deepseek models load failed: ${t.message}")
        }
    }
    Column(Modifier.fillMaxWidth()) {
        Text("模型", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Text("填入各提供商的 API 密钥即可使用其模型。", color = DshColors.labelTertiary, fontSize = 14.sp, lineHeight = 22.sp)
        Spacer(Modifier.height(24.dp))
        ProviderCard(
            apiKey = apiKey,
            onApiKeyChange = { apiKey = it },
            configured = configured,
            saving = saving,
            notice = apiKeyNotice,
            onCancel = {
                apiKey = ""
                apiKeyNotice = null
            },
            onRemove = {
                if (connection != null && !saving) {
                    saving = true
                    apiKeyNotice = null
                    credentialScope.launch {
                        try {
                            DshApiClient(connection).credentialsUnset(DEEPSEEK_OFFICIAL_KEY_REF)
                            configured = false
                            apiKeyNotice = "已移除保存的 API 密钥"
                            Log.i("DshSettings", "credentials/unset ok: $DEEPSEEK_OFFICIAL_KEY_REF")
                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                            apiKeyNotice = "移除 API 密钥失败：${t.message ?: "未知错误"}"
                            Log.w("DshSettings", "credentials/unset failed: ${t.message}")
                        }
                        saving = false
                    }
                }
            },
            onSave = {
                val value = apiKey.trim()
                if (value.isNotEmpty() && connection != null && !saving) {
                    saving = true
                    apiKeyNotice = null
                    credentialScope.launch {
                        try {
                            DshApiClient(connection).credentialsSet(DEEPSEEK_OFFICIAL_KEY_REF, value)
                            apiKey = ""
                            configured = true
                            apiKeyNotice = "API 密钥已保存"
                            Log.i("DshSettings", "credentials/set ok: $DEEPSEEK_OFFICIAL_KEY_REF")
                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                            apiKeyNotice = "保存 API 密钥失败：${t.message ?: "未知错误"}"
                            Log.w("DshSettings", "credentials/set failed: ${t.message}")
                        }
                        saving = false
                    }
                }
            },
            models = modelIds,
            modelBusy = modelBusy,
            modelNotice = modelNotice,
            onDeleteModel = { id ->
                if (!modelBusy && connection != null) {
                    modelBusy = true
                    modelNotice = null
                    credentialScope.launch {
                        try {
                            val conn = connection
                            val ns = DshApiClient(conn).settingsDescribe().firstOrNull { it.ns == "llm-deepseek" }
                            val modelsArr = ns?.value?.optJSONArray("models") ?: JSONArray()
                            val filtered = JSONArray()
                            for (i in 0 until modelsArr.length()) {
                                val o = modelsArr.optJSONObject(i) ?: continue
                                if (o.optString("id") != id) filtered.put(o)
                            }
                            DshApiClient(conn).settingsUpdate("llm-deepseek", JSONObject().put("models", filtered))
                            modelIds = modelIds.filter { it != id }
                            modelNotice = "已删除模型 $id"
                            Log.i("DshSettings", "settings/update ok: llm-deepseek.models delete $id remaining=${modelIds.joinToString(",")}")
                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                            modelNotice = "删除模型失败：${t.message ?: "未知错误"}"
                            Log.w("DshSettings", "settings/update failed: llm-deepseek.models delete $id: ${t.message}")
                        }
                        modelBusy = false
                    }
                }
            },
            onAddModel = { addModelOpen = true; addModelNotice = null },
            onOpenConfig = onOpenConfig,
        )
        Spacer(Modifier.height(24.dp))
        AddProviderButton(onClick = onOpenConfig)
    }
    if (addModelOpen) {
        Dialog(onDismissRequest = { if (!addModelBusy) addModelOpen = false }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Text("添加模型", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                Text("模型 ID（必填）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = addModelId,
                        onValueChange = { addModelId = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("显示名称（可空，默认同 ID）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = addModelName,
                        onValueChange = { addModelName = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (addModelNotice != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(addModelNotice.orEmpty(), color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier.height(32.dp).clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button, enabled = !addModelBusy) { addModelOpen = false }.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!addModelBusy && addModelId.isNotBlank()) DshColors.accent else DshColors.bgLayer3)
                            .clickable(role = Role.Button, enabled = !addModelBusy && addModelId.isNotBlank()) {
                                val conn = connection
                                if (conn != null) {
                                    addModelBusy = true
                                    addModelNotice = null
                                    credentialScope.launch {
                                        try {
                                            val ns = DshApiClient(conn).settingsDescribe().firstOrNull { it.ns == "llm-deepseek" }
                                            val arr = ns?.value?.optJSONArray("models") ?: JSONArray()
                                            val id = addModelId.trim()
                                            for (i in 0 until arr.length()) {
                                                if (arr.optJSONObject(i)?.optString("id") == id) {
                                                    throw IllegalStateException("模型 ID 已存在")
                                                }
                                            }
                                            val next = JSONArray()
                                            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { next.put(it) }
                                            val entry = JSONObject().put("id", id)
                                            val name = addModelName.trim()
                                            if (name.isNotEmpty()) entry.put("name", name)
                                            next.put(entry)
                                            DshApiClient(conn).settingsUpdate("llm-deepseek", JSONObject().put("models", next))
                                            modelIds = modelIds + id
                                            addModelOpen = false
                                            addModelId = ""
                                            addModelName = ""
                                            modelNotice = "已添加模型 $id"
                                            Log.i("DshSettings", "settings/update ok: llm-deepseek.models add $id total=${modelIds.size}")
                                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            addModelNotice = "添加失败：${t.message ?: "未知错误"}"
                                            Log.w("DshSettings", "settings/update failed: llm-deepseek.models add: ${t.message}")
                                        }
                                        addModelBusy = false
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("添加", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderCard(
    apiKey: String,
    onApiKeyChange: (String) -> Unit,
    configured: Boolean?,
    saving: Boolean,
    notice: String?,
    models: List<String>,
    modelBusy: Boolean,
    modelNotice: String?,
    onDeleteModel: (String) -> Unit,
    onAddModel: () -> Unit,
    onCancel: () -> Unit,
    onRemove: () -> Unit,
    onSave: () -> Unit,
    onOpenConfig: () -> Unit = {},
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(FieldBackground)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("DeepSeek API", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(8.dp))
            Text("deepseek-official", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("API 密钥", color = DshColors.labelSecondary, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(10.dp))
                Icon(
                    DshIcons.questionOutlineRegular,
                    contentDescription = null,
                    tint = DshColors.labelTertiary,
                    modifier = Modifier.size(14.dp),
                )
            }
            ApiKeyField(apiKey, onApiKeyChange)
            if (configured == false && apiKey.isBlank()) {
                Text(
                    "未检测到环境变量。请填写 API 密钥，或设置环境变量 DEEPSEEK_API_KEY。",
                    color = Color(0xFFDD8629),
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
            if (notice != null) {
                Text(notice, color = DshColors.accent, fontSize = 12.sp, lineHeight = 18.sp)
            }
            if (configured == true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("已配置 API 密钥", color = DshColors.accent, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .height(24.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button, enabled = !saving, onClick = onRemove)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("移除", color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        ProviderModelsSection(models, modelBusy, modelNotice, onDeleteModel, onAddModel)
        Spacer(Modifier.height(14.dp))
        AdvancedSection(onOpenConfig = onOpenConfig)
        Spacer(Modifier.height(14.dp))
        SettingsDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(58.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, enabled = !saving, onClick = onCancel),
                contentAlignment = Alignment.Center,
            ) {
                Text("取消", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (!saving && apiKey.isNotBlank()) DshColors.buttonPrimaryFill else FieldBackground)
                    .clickable(role = Role.Button, enabled = !saving && apiKey.isNotBlank(), onClick = onSave),
                contentAlignment = Alignment.Center,
            ) {
                Text("保存", color = DshColors.buttonPrimaryText, fontSize = 14.sp, lineHeight = 22.sp)
            }
        }
    }
}

@Composable
private fun ApiKeyField(value: String, onValueChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(12.dp))
        .background(DshColors.bgLayer1)
            .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) {
            Text(
                "留空使用环境认证（DEEPSEEK_API_KEY）",
                color = DshColors.labelSecondary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 12.dp),
                maxLines = 1,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp),
            cursorBrush = SolidColor(DshColors.accent),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        )
    }
}

@Composable
private fun ProviderModelsSection(
    models: List<String>,
    busy: Boolean,
    notice: String?,
    onDeleteModel: (String) -> Unit,
    onAddModel: () -> Unit,
) {
    var expanded by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Row(
            modifier = Modifier
                .height(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button) { expanded = !expanded }
                .padding(start = 4.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("模型", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(2.dp))
            Icon(
                DshIcons.chevronDownOutlineRegular,
                contentDescription = null,
                tint = DshColors.labelPrimary,
                modifier = Modifier.size(14.dp).graphicsLayer { rotationZ = if (expanded) 0f else -90f },
            )
        }
        if (expanded) {
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                models.forEach { id ->
                    ModelEntryRow(id, enabled = !busy, onDelete = { onDeleteModel(id) })
                }
            }
            if (notice != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    notice,
                    color = if (notice.contains("失败")) DshColors.error else DshColors.labelSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .width(90.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onAddModel),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(DshIcons.plusOutlineMedium, contentDescription = null, tint = DshColors.labelPrimary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("添加模型", color = DshColors.labelPrimary, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun ModelEntryRow(name: String, enabled: Boolean = true, onDelete: () -> Unit = {}) {
    var expanded by remember(name) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, SettingsBorder, RoundedCornerShape(16.dp))
                .padding(start = 22.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                name,
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { expanded = !expanded },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    DshIcons.chevronDownOutlineRegular,
                    contentDescription = if (expanded) "收起模型 $name" else "展开模型 $name",
                    tint = DshColors.labelTertiary,
                    modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = if (expanded) 0f else -90f },
                )
            }
            Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, enabled = enabled, onClick = onDelete), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "删除 $name",
                    tint = DshColors.labelTertiary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        if (expanded) {
            Text(
                "模型 ID：$name · 提供商：deepseek-official · ${if (enabled) "已启用" else "已停用"}",
                color = DshColors.labelTertiary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(start = 22.dp, end = 4.dp, top = 2.dp, bottom = 6.dp),
            )
        }
    }
}

@Composable
private fun AdvancedSection(onOpenConfig: () -> Unit = {}) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button) { expanded = !expanded }.padding(start = 4.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("高级设置", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(2.dp))
            Icon(
                DshIcons.chevronDownOutlineRegular,
                contentDescription = if (expanded) "收起高级设置" else "展开高级设置",
                tint = DshColors.labelPrimary,
                modifier = Modifier.size(14.dp).graphicsLayer { rotationZ = if (expanded) 0f else -90f },
            )
        }
        if (expanded) {
            Spacer(Modifier.height(4.dp))
            Text(
                "提供商 ID：deepseek-official。API 密钥和模型列表可在此页管理；Base URL、默认模型等高级选项由 Host 的 settings 配置管理。",
                color = DshColors.labelTertiary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "打开配置文档",
                color = DshColors.accent,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onOpenConfig).padding(vertical = 4.dp, horizontal = 2.dp),
            )
        }
    }
}

@Composable
private fun AddProviderButton(onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(20.dp))
            .drawBehind {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.16f),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f),
                    ),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                )
            }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(DshIcons.plusOutlineMedium, contentDescription = null, tint = DshColors.labelPrimary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("添加模型提供商", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun RemoteSettingsTab(connectionUrl: String, connection: DshConnection?) {
    var devices by remember { mutableStateOf<List<DshDeviceInfo>>(emptyList()) }
    var currentDeviceId by remember { mutableStateOf("") }
    var devicesError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(connection) {
        val conn = connection ?: return@LaunchedEffect
        try {
            val list = DshApiClient(conn).deviceHubList()
            devices = list.devices
            currentDeviceId = list.currentDeviceId
            devicesError = null
            Log.i(
                "DshSettings",
                "deviceHub/list ok: devices=${list.devices.size} current=$currentDeviceId " +
                    "states=${list.devices.joinToString(",") { it.statuses.joinToString("/") }}",
            )
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            devicesError = t.message ?: "读取设备失败"
            Log.w("DshSettings", "deviceHub/list failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(28.dp)) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("远程连接", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
            RemoteWarningCard()
            RemoteAddressCard(connectionUrl)
            RemotePairingCard()
        }
        RemoteDevicesSection(devices, currentDeviceId, devicesError)
    }
}

@Composable
private fun RemoteWarningCard() {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF27241F))
            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), shape)
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = Color(0xFFF59E0B),
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "当前地址无法用于跨设备登录。请用另一台设备能访问的地址重新启动服务。",
                color = DshColors.labelPrimary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
            )
            Column(Modifier.padding(start = 20.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Row {
                    Text("1.", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                    Spacer(Modifier.width(5.dp))
                    Text("两台设备在同一局域网时，可用局域网 IP。", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                }
                Row {
                    Text("2.", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "通过 VPN 或公网访问时，可用已开通访问的 VPN 地址或公网 IP。",
                        color = DshColors.labelPrimary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun RemoteAddressCard(connectionUrl: String) {
    val clipboard = LocalClipboardManager.current
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SettingsBackground)
            .border(1.dp, SettingsBorder, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("访问地址", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
            .border(1.dp, DshColors.borderL2, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    "$connectionUrl/?token=…",
                    color = DshColors.labelPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(FieldBackground)
                    .clickable(role = Role.Button) { clipboard.setText(AnnotatedString(connectionUrl)) },
                contentAlignment = Alignment.Center,
            ) {
                Text("复制链接", color = DshColors.labelPrimary, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun RemotePairingCard() {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SettingsBackground)
            .border(1.dp, SettingsBorder, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("配对申请", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
        Text(
            "在另一台设备上打开此应用并申请配对，核对两端配对码后再批准",
            color = DshColors.labelPrimary,
            fontSize = 13.sp,
            lineHeight = 20.sp,
        )
    }
}

@Composable
private fun RemoteDevicesSection(devices: List<DshDeviceInfo>, currentDeviceId: String, error: String?) {
    Column(Modifier.fillMaxWidth()) {
        Text("设备管理", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(12.dp))
        if (error != null) {
            Text("读取设备失败：$error", color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
        } else if (devices.isEmpty()) {
            Text("暂无设备", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                devices.forEach { device ->
                    DeviceRow(device, device.id == currentDeviceId)
                }
            }
        }
    }
}

@Composable
private fun DeviceRow(device: DshDeviceInfo, isCurrent: Boolean) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SettingsBorder, shape)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Language,
                contentDescription = null,
                tint = DshColors.labelSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                deviceDisplayLabel(device),
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            val status = device.statuses.firstOrNull().orEmpty()
            when (status) {
                "live" -> RemoteBadge("在线", Color(0xFF233C2C), Color(0xFF92E0B0))
                "preparing" -> RemoteBadge("准备中", Color(0xFF3A3321), Color(0xFFF0C36A))
                else -> if (status.isNotBlank()) RemoteBadge(status, DshColors.bgLayer3, DshColors.labelSecondary)
            }
            if (isCurrent) {
                Spacer(Modifier.width(8.dp))
                RemoteBadge("当前设备", Color(0xFF34415B), Color(0xFFA0C2FE))
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.padding(start = 26.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("最近登录", color = DshColors.labelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.width(6.dp))
            Text(formatDeviceTime(device.lastLoginAt), color = DshColors.labelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

private fun deviceDisplayLabel(device: DshDeviceInfo): String {
    val platform = device.platform.replaceFirstChar { it.uppercase() }
    return when {
        device.browserName.isNotBlank() && platform.isNotBlank() -> "$platform 上的 ${device.browserName}"
        device.browserName.isNotBlank() -> device.browserName
        platform.isNotBlank() -> "$platform · ${device.kind.ifBlank { "设备" }}"
        else -> device.kind.ifBlank { "设备" }
    }
}

private fun formatDeviceTime(millis: Long): String {
    if (millis <= 0L) return "—"
    return try {
        java.text.SimpleDateFormat("yyyy/M/d HH:mm", java.util.Locale.getDefault()).format(java.util.Date(millis))
    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
        "—"
    }
}

@Composable
private fun RemoteBadge(label: String, background: Color, foreground: Color) {
    Box(
        modifier = Modifier.height(18.dp).clip(RoundedCornerShape(4.dp)).background(background).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = foreground, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

private data class AgentPresetInfo(
    val id: String,
    val title: String,
    val description: String,
)

private val AGENT_PRESETS = listOf(
    AgentPresetInfo(
        "standard",
        "标准模式",
        "处理代码、文件和资料，适合大多数任务。Agent 会按需使用检索、编辑和终端等工具。",
    ),
    AgentPresetInfo(
        "chat",
        "聊天模式",
        "接近 DeepSeek 网页端的对话体验：按需联网搜索、阅读链接后作答。不读写文件，也不运行命令。",
    ),
    AgentPresetInfo(
        "ptc",
        "PTC 模式",
        "包含标准模式的所有能力，更适合批量调用工具，并对结果进行筛选、整理、去重、统计或汇总的任务。",
    ),
    AgentPresetInfo(
        "minimal",
        "极简模式",
        "Agent 使用终端和图片读取工具，并支持上下文压缩，适合测试和对比其基础表现。",
    ),
    AgentPresetInfo(
        "cordis",
        "创造模式",
        "用对话定制 DSH：让 Agent 编写插件，添加新功能或界面；也能组合工具和提示词，创建自己的模式。",
    ),
)

@Composable
private fun AgentPresetsTab(connection: DshConnection? = null, onAskAgent: (String) -> Unit = {}) {
    var selectedPreset by remember { mutableStateOf("standard") }
    var presetIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var presetNotice by remember { mutableStateOf<String?>(null) }
    var presetSaving by remember { mutableStateOf(false) }
    val presetScope = rememberCoroutineScope()
    LaunchedEffect(connection) {
        val conn = connection ?: return@LaunchedEffect
        try {
            val roster = DshApiClient(conn).agentPresetsList()
            presetIds = roster.sortedBy { it.order }.map { it.id }
            selectedPreset = roster.firstOrNull { it.isDefault }?.id ?: presetIds.firstOrNull() ?: "standard"
            Log.i("DshSettings", "agentPresets/list ok: ${presetIds.joinToString("|")} default=$selectedPreset")
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            presetNotice = "读取 Agent 预设失败：${t.message ?: "未知错误"}"
            Log.w("DshSettings", "agentPresets/list failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
    val shownPresets = if (presetIds.isEmpty()) AGENT_PRESETS else presetIds.map { id ->
        AGENT_PRESETS.firstOrNull { it.id == id } ?: AgentPresetInfo(id, id, "")
    }
    Column(Modifier.fillMaxWidth()) {
        Text("Agent 预设", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Text(
            "选择 Agent 的工具和工作方式。日常任务用「标准模式」，扩展 DSH 的能力用「创造模式」。",
            color = DshColors.labelTertiary,
            fontSize = 14.sp,
            lineHeight = 22.sp,
        )
        if (presetNotice != null) {
            Spacer(Modifier.height(8.dp))
            Text(presetNotice!!, color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.height(24.dp))
        Text("内置", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            shownPresets.forEach { preset ->
                AgentPresetCard(
                    preset = preset,
                    isDefault = preset.id == selectedPreset,
                    onSelect = {
                        if (!presetSaving && preset.id != selectedPreset) {
                            val conn = connection
                            if (conn == null) {
                                selectedPreset = preset.id
                            } else {
                                presetSaving = true
                                presetNotice = null
                                presetScope.launch {
                                    try {
                                        DshApiClient(conn).settingsUpdate(
                                            "agent-preset-registry",
                                            JSONObject().put("selectedDefault", preset.id),
                                        )
                                        selectedPreset = preset.id
                                        Log.i("DshSettings", "settings/update ok: agent-preset-registry.selectedDefault=${preset.id}")
                                        val refreshed = runCatching { DshApiClient(conn).agentPresetsList() }.getOrNull()
                                        if (refreshed != null) {
                                            presetIds = refreshed.sortedBy { it.order }.map { it.id }
                                            selectedPreset = refreshed.firstOrNull { it.isDefault }?.id ?: preset.id
                                        }
                                    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                        presetNotice = "保存失败：${t.message ?: "未知错误"}"
                                        Log.w("DshSettings", "settings/update failed: agent-preset-registry: ${t.message}")
                                    }
                                    presetSaving = false
                                }
                            }
                        }
                    },
                )
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("自定义", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(20.dp))
                .clickable(role = Role.Button) { onAskAgent(PRESET_AGENT_PROMPT) },
            contentAlignment = Alignment.Center,
        ) {
            Text("让 Agent 帮我创建预设模式", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun AgentPresetCard(preset: AgentPresetInfo, isDefault: Boolean, onSelect: () -> Unit) {
    var helpDialog by remember(preset.id) { mutableStateOf<String?>(null) }
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(FieldBackground)
                    .border(1.dp, if (isDefault) DshColors.labelTertiary else SettingsBorder, shape),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onSelect).padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        preset.title,
                        color = DshColors.labelPrimary,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(6.dp))
                    if (isDefault) NewTaskDefaultBadge() else BuiltInBadge()
                }
                Text(
                    preset.id,
                    color = DshColors.labelTertiary,
                    fontSize = 11.sp,
                    lineHeight = 21.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Text(
                preset.description,
                color = DshColors.labelSecondary,
                fontSize = 13.sp,
                lineHeight = 20.15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(49.dp).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PresetFooterButton("模式说明") { helpDialog = "mode" }
            Spacer(Modifier.width(2.dp))
            PresetFooterButton("如何使用") { helpDialog = "how" }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(6.dp))
                    .clickable {},
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.width(8.dp).height(1.dp).background(DshColors.labelTertiary))
            }
        }
    }
    if (helpDialog != null) {
        Dialog(onDismissRequest = { helpDialog = null }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Text(
                    if (helpDialog == "mode") "模式说明" else "如何使用",
                    color = DshColors.labelPrimary,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    preset.title,
                    color = DshColors.labelPrimary,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (helpDialog == "mode") {
                        "${preset.description}\n\n预设标识：${preset.id}${if (isDefault) " · 新任务默认" else ""}"
                    } else {
                        "点按此预设卡可把它设为当前默认模式（会写入本机 Host 配置）。回到聊天页新建任务后会使用当前默认预设。\n\n当前状态：${if (isDefault) "新任务默认" else "未设为默认"}。"
                    },
                    color = DshColors.labelSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FieldBackground)
                            .clickable { helpDialog = null }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("关闭", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun NewTaskDefaultBadge() {
    Box(
        modifier = Modifier.height(19.dp).clip(RoundedCornerShape(999.dp)).background(DshColors.buttonPrimaryFill).padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("新任务默认", color = FieldBackground, fontSize = 11.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun BuiltInBadge() {
    Box(
        modifier = Modifier
            .height(19.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, SettingsBorder, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("内置", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PresetFooterButton(label: String, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier.width(60.dp).height(36.dp).clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 22.sp, maxLines = 1)
    }
}
