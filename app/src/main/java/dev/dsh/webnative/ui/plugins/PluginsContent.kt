package dev.dsh.webnative.ui.plugins

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import android.util.Log
import dev.dsh.webnative.data.DshApiClient
import dev.dsh.webnative.data.DshConnection
import dev.dsh.webnative.data.DshPluginInfo
import dev.dsh.webnative.data.DshPluginInventory
import dev.dsh.webnative.data.DshPluginBundle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.dsh.webnative.ui.chat.ChatUiState
import dev.dsh.webnative.ui.chat.SidebarOpener
import dev.dsh.webnative.ui.icons.DshIcons
import dev.dsh.webnative.ui.theme.DshColors

@Immutable
private data class PluginEntry(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val experimental: Boolean = false,
    val hasSwitch: Boolean = false,
    val defaultOn: Boolean = false,
)

private val BUILTIN_PLUGINS = listOf(
    PluginEntry(
        "子智能体", "设置子智能体的递归层级、数量和模型。", DshIcons.agentsOutlineRegular,
    ),
    PluginEntry(
        "网页搜索与获取", "选择网页搜索与网页获取使用的提供方。", DshIcons.searchOutlineRegular,
    ),
    PluginEntry(
        "Agent 循环", "控制 Agent 派发工具调用的方式。", DshIcons.sparkleRegular,
    ),
    PluginEntry(
        "终端", "限制每条命令最多能跑多久、最多输出多少内容。", DshIcons.terminalOutlineRegular,
    ),
    PluginEntry(
        "自动电脑操作", "允许智能体直接操作电脑上的应用程序。", DshIcons.cursorOutlineRegular,
        hasSwitch = true, defaultOn = true,
    ),
)

private val EXPERIMENTAL_PLUGINS = listOf(
    PluginEntry(
        "语音输入",
        "登录 DeepSeek 账号或配置 API Key 后使用云端识别转写录音，也可以下载本地 SenseVoice 模型。",
        Icons.Outlined.GraphicEq, experimental = true, hasSwitch = true,
    ),
    PluginEntry(
        "语音朗读",
        "登录 DeepSeek 账号或配置 API Key 后，朗读助手回复。使用 DeepSeek 云端语音合成，按字符计费。",
        Icons.Outlined.VolumeUp, experimental = true, hasSwitch = true,
    ),
    PluginEntry(
        "自定义插件索引",
        "在插件页添加“发现”标签页，从你添加的插件索引中浏览和安装插件。",
        Icons.Outlined.Apps, experimental = true, hasSwitch = true,
    ),
    PluginEntry(
        "自动授权审查",
        "提供“自动审查”访问模式：每次工具调用前，由模型对照你的要求检查，获准的调用立即运行，被拒绝的调用等你审批。",
        Icons.Outlined.VerifiedUser, experimental = true, hasSwitch = true,
    ),
    PluginEntry(
        "变更请求与工作树",
        "在会话侧栏集中跟踪关联的代码变更请求，支持 GitHub PR 以及 GitLab MR：查看检查状态、评审意见与代码差异，并把修改建议交给智能体继续处理。也可查看本地改动，用独立工作树隔离任务。GitHub 功能需要本机安装 gh 并登录。GitLab 合并请求需要本机安装 glab 并登录。",
        Icons.Outlined.AccountTree, experimental = true, hasSwitch = true,
    ),
    PluginEntry(
        "连接器", "在“插件”页新增“连接器”标签，可查看、安装和打开官方连接器。",
        Icons.Outlined.Extension, experimental = true, hasSwitch = true,
    ),
)

/** Split comma/newline-separated pending build package names for installBundle options. */
internal fun parseApprovedBuilds(raw: String): List<String> =
    raw.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.distinct()

internal fun pluginReadOnlyLabel(reason: String?): String = when (reason) {
    "management-required" -> "只读 · 需管理权限"
    "unaddressable" -> "只读 · 不可寻址"
    else -> "只读"
}

/**
 * The DSH mobile plugin page measured at 390×844
 * (`docs/reference/measurements/plugins-metrics.json`).
 */
@Composable
fun PluginsContent(
    state: ChatUiState,
    onStateChange: (ChatUiState) -> Unit,
    connection: DshConnection? = null,
) {
    var inventory by remember { mutableStateOf<DshPluginInventory?>(null) }
    var inventoryError by remember { mutableStateOf<String?>(null) }
    var inventoryLoading by remember { mutableStateOf(false) }
    var enabledLimit by remember { mutableStateOf(12) }
    var disabledLimit by remember { mutableStateOf(12) }
    var bundles by remember { mutableStateOf<List<DshPluginBundle>?>(null) }
    var bundlesError by remember { mutableStateOf<String?>(null) }
    var bundlesLimit by remember { mutableStateOf(8) }
    var refreshKey by remember { mutableStateOf(0) }
    var pluginQuery by remember { mutableStateOf("") }
    var pluginActionBusy by remember { mutableStateOf(emptySet<String>()) }
    var pluginActionMessage by remember { mutableStateOf<String?>(null) }
    var addOpen by remember { mutableStateOf(false) }
    var addSpec by remember { mutableStateOf("") }
    var addEnabled by remember { mutableStateOf(true) }
    var addExact by remember { mutableStateOf(false) }
    var addRegistry by remember { mutableStateOf("") }
    var addApproved by remember { mutableStateOf("") }
var addBusy by remember { mutableStateOf(false) }
var addMessage by remember { mutableStateOf<String?>(null) }
var addJob by remember { mutableStateOf<Job?>(null) }
    var removeTarget by remember { mutableStateOf<DshPluginBundle?>(null) }
var removeBusy by remember { mutableStateOf(false) }
var removeMessage by remember { mutableStateOf<String?>(null) }
var removeJob by remember { mutableStateOf<Job?>(null) }
    var helpOpen by remember { mutableStateOf(false) }
    val pluginScope = rememberCoroutineScope()
    if (helpOpen) {
        Dialog(onDismissRequest = { helpOpen = false }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Text(
                    "插件说明",
                    color = DshColors.labelPrimary,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "• 本机插件：开关会启用/禁用 Host 当前 profile 中可管理的插件；只读条目显示原因并禁用开关。\n" +
                        "• 插件包：可切换已安装 bundle 的启用状态，或移除；「安装插件包」可填包规格、Registry（可选）、保存精确版本和批准构建脚本的包名。\n" +
                        "• 刷新会重新请求 Host 的 inventory / bundles，状态以 Host 返回为准。",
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
                            .background(DshColors.bgLayer2)
                            .clickable(role = Role.Button) { helpOpen = false }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("关闭", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                }
            }
        }
    }
    LaunchedEffect(connection, refreshKey) {
        val conn = connection
        if (conn == null) {
            inventoryError = "未连接 DSH"
            inventory = null
            return@LaunchedEffect
        }
        inventoryLoading = true
        inventoryError = null
        try {
            val loaded = DshApiClient(conn).pluginInventoryList()
            inventory = loaded
            Log.i(
                "DshPlugins",
                "pluginInventory/list ok: entries=${loaded.entries.size} enabled=${loaded.entries.count { it.enabled }} " +
                    "agentPresets=${loaded.agentPresets} managementAvailable=${loaded.managementAvailable} " +
                    "readOnly=${loaded.entries.count { !it.readOnlyReason.isNullOrBlank() }}",
            )
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            inventoryError = t.message ?: "加载失败"
            Log.w("DshPlugins", "pluginInventory/list failed: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            inventoryLoading = false
        }
    }
    LaunchedEffect(connection, refreshKey) {
        val conn = connection ?: return@LaunchedEffect
        try {
            val list = DshApiClient(conn).pluginListBundles()
            bundles = list
            bundlesError = null
            Log.i(
                "DshPlugins",
                "pluginManager/listBundles ok: count=${list.size} enabled=${list.count { it.enabled }} installed=${list.count { it.installed }}",
            )
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            bundlesError = t.message ?: "加载失败"
            Log.w("DshPlugins", "pluginManager/listBundles failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
    LaunchedEffect(pluginQuery) {
        enabledLimit = 12
        disabledLimit = 12
        bundlesLimit = 8
    }
    fun toggleBundle(bundle: DshPluginBundle) {
        val conn = connection ?: return
        if (bundle.name in pluginActionBusy) return
        pluginActionBusy = pluginActionBusy + bundle.name
        pluginActionMessage = null
        pluginScope.launch {
            try {
                val result = DshApiClient(conn).pluginSetBundleEnabled(bundle.name, !bundle.enabled)
                Log.i(
                    "DshPlugins",
                    "setBundleEnabled ok: name=${bundle.name} enabled=${result.enabled} changed=${result.changed} " +
                        "application=${result.application} warnings=${result.warningCount}",
                )
                val shownBundles = DshApiClient(conn).pluginListBundles()
                bundles = shownBundles
                Log.i(
                    "DshPlugins",
                    "pluginManager/listBundles after toggle: count=${shownBundles.size} enabled=${shownBundles.count { it.enabled }}",
                )
                inventory = DshApiClient(conn).pluginInventoryList()
                pluginActionMessage = "已${if (result.enabled) "启用" else "禁用"}插件包 ${bundle.name}（${result.application}）"
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                pluginActionMessage = "插件包切换失败：${t.message ?: "未知错误"}"
                Log.w("DshPlugins", "setBundleEnabled failed: ${t.javaClass.simpleName}: ${t.message}")
            } finally {
                pluginActionBusy = pluginActionBusy - bundle.name
            }
        }
    }
    fun togglePlugin(info: DshPluginInfo) {
        val conn = connection ?: return
        if (info.entryId in pluginActionBusy) return
        pluginActionBusy = pluginActionBusy + info.entryId
        pluginActionMessage = null
        pluginScope.launch {
            try {
                val result = DshApiClient(conn).pluginSetEnabled(info.entryId, !info.enabled)
                Log.i(
                    "DshPlugins",
                    "setPluginEnabled ok: id=${info.entryId} enabled=${result.enabled} changed=${result.changed} " +
                        "application=${result.application} warnings=${result.warningCount}",
                )
                val loaded = DshApiClient(conn).pluginInventoryList()
                inventory = loaded
                Log.i(
                    "DshPlugins",
                    "pluginInventory/list after toggle: entries=${loaded.entries.size} enabled=${loaded.entries.count { it.enabled }}",
                )
                pluginActionMessage = "已${if (result.enabled) "启用" else "禁用"} ${info.title}（${result.application}）"
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                pluginActionMessage = "切换失败：${t.message ?: "未知错误"}"
                Log.w("DshPlugins", "setPluginEnabled failed: ${t.javaClass.simpleName}: ${t.message}")
            } finally {
                pluginActionBusy = pluginActionBusy - info.entryId
            }
        }
    }
    fun installBundle() {
        val spec = addSpec.trim()
        if (spec.isEmpty()) {
            addMessage = "请输入包名或本地路径"
            return
        }
        val conn = connection
        if (conn == null) {
            addMessage = "未连接 DSH"
            return
        }
        if (addBusy) return
        addBusy = true
        addMessage = null
        addJob = pluginScope.launch {
            try {
                val result = DshApiClient(conn).pluginInstallBundle(
                    spec,
                    addEnabled,
                    addExact,
                    addRegistry.ifBlank { null },
                    parseApprovedBuilds(addApproved),
                )
                Log.i("DshPlugins", "installBundle returned spec=$spec value=${result.toString().take(1200)}")
                val application = result.optString("application", "")
                val stage = result.optString("stage", "install")
                val exitCode = result.optJSONObject("packageResult")?.optInt("exitCode", 0) ?: 0
                if (application == "failed" || exitCode != 0) {
                    addMessage = "安装失败（$stage / ${application.ifBlank { "unknown" }}" +
                        (if (exitCode != 0) " / exit $exitCode" else "") + "）"
                    Log.w("DshPlugins", "installBundle did not apply: application=$application stage=$stage exitCode=$exitCode")
                } else {
                    addOpen = false
                    addSpec = ""
                    pluginActionMessage = "安装完成：$spec（${application.ifBlank { "unknown" }}）"
                    refreshKey += 1
                }
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                addMessage = "安装失败：${t.message ?: "未知错误"}"
                Log.w("DshPlugins", "installBundle failed: ${t.javaClass.simpleName}: ${t.message}")
            } finally {
                addBusy = false
                addJob = null
            }
        }
    }
    fun removeBundle(bundle: DshPluginBundle) {
        val conn = connection
        if (conn == null) {
            removeMessage = "未连接 DSH"
            return
        }
        if (removeBusy) return
        removeBusy = true
        removeMessage = null
        removeJob = pluginScope.launch {
            try {
                val result = DshApiClient(conn).pluginRemoveBundle(bundle.name)
                Log.i("DshPlugins", "removeBundle returned name=${bundle.name} value=${result.toString().take(1200)}")
                val application = result.optString("application", "")
                val stage = result.optString("stage", "remove")
                val exitCode = result.optJSONObject("packageResult")?.optInt("exitCode", 0) ?: 0
                if (application == "failed" || exitCode != 0) {
                    removeMessage = "移除失败（$stage / ${application.ifBlank { "unknown" }}" +
                        (if (exitCode != 0) " / exit $exitCode" else "") + "）"
                    Log.w("DshPlugins", "removeBundle did not apply: application=$application stage=$stage exitCode=$exitCode")
                } else {
                    removeTarget = null
                    pluginActionMessage = "已移除插件包 ${bundle.name}（${application.ifBlank { "unknown" }}）"
                    refreshKey += 1
                }
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                removeMessage = "移除失败：${t.message ?: "未知错误"}"
                Log.w("DshPlugins", "removeBundle failed: ${t.javaClass.simpleName}: ${t.message}")
            } finally {
                removeBusy = false
                removeJob = null
            }
        }
    }
    Box(Modifier.fillMaxSize().background(DshColors.bgBase)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 48.dp),
        ) {
            Spacer(Modifier.height(48.dp))
            PluginsHeader(onRefresh = {
                refreshKey += 1
                pluginActionMessage = null
                Log.i("DshPlugins", "refresh requested key=$refreshKey")
            }, onAdd = {
                addSpec = ""
                addEnabled = true
                addExact = false
                addRegistry = ""
                addApproved = ""
                addMessage = null
                addOpen = true
            }, onHelp = { helpOpen = true })
            Spacer(Modifier.height(32.dp))
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DshColors.bgLayer1)
                        .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (pluginQuery.isEmpty()) {
                        Text("搜索插件 / 插件包", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    BasicTextField(
                        value = pluginQuery,
                        onValueChange = { pluginQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                val query = pluginQuery.trim().lowercase()
                val currentInventory = inventory
                val actionMessage = pluginActionMessage
                if (actionMessage != null) {
                    Text(actionMessage, color = DshColors.accent, fontSize = 12.sp, lineHeight = 18.sp)
                }
                if (inventoryLoading && currentInventory == null) {
                    Text("正在读取插件清单…", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                } else if (inventoryError != null) {
                    Text(
                        "插件清单加载失败：$inventoryError",
                        color = DshColors.labelSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    )
                } else if (currentInventory != null) {
                    val allEnabled = currentInventory.entries.filter { it.enabled }
                    val allDisabled = currentInventory.entries.filterNot { it.enabled }
                    fun matchesQuery(info: DshPluginInfo): Boolean =
                        query.isEmpty() ||
                            info.title.lowercase().contains(query) ||
                            info.description.lowercase().contains(query) ||
                            info.moduleName.lowercase().contains(query) ||
                            info.entryId.lowercase().contains(query)
                    val enabledEntries = allEnabled.filter { matchesQuery(it) }
                    val disabledEntries = allDisabled.filter { matchesQuery(it) }
                    val matchedCount = enabledEntries.size + disabledEntries.size
                    Text(
                        "本机插件 ${currentInventory.entries.size} 项 · 已启用 ${allEnabled.size} · 未启用 ${allDisabled.size}" +
                            (if (query.isEmpty()) "" else " · 匹配 $matchedCount 项") +
                            if (currentInventory.managementAvailable) "" else " · 只读",
                        color = DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    val allBundles = bundles
                    val currentBundles = allBundles?.filter {
                        query.isEmpty() || it.name.lowercase().contains(query) || it.description.lowercase().contains(query)
                    }
                    if (bundlesError != null) {
                        Text(
                            "插件包加载失败：$bundlesError",
                            color = DshColors.labelSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                    } else if (currentBundles != null) {
                        Text(
                            "插件包 ${currentBundles.size} 项 · 已启用 ${currentBundles.count { it.enabled }} · 已安装 ${currentBundles.count { it.installed }}",
                            color = DshColors.labelSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            currentBundles.take(bundlesLimit).forEach { bundle ->
                                RealPluginBundleRow(
                                    bundle,
                                    pending = bundle.name in pluginActionBusy,
                                    onToggle = { toggleBundle(bundle) },
                                    onRemove = if (bundle.removable) {
                                        {
                                            removeMessage = null
                                            removeTarget = bundle
                                        }
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                        if (bundlesLimit < currentBundles.size) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(role = Role.Button) { bundlesLimit = minOf(bundlesLimit + 20, currentBundles.size) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "显示更多插件包（还有 ${currentBundles.size - bundlesLimit} 项）",
                                    color = DshColors.accent,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                )
                            }
                        }
                    }
                    if (query.isNotEmpty() && enabledEntries.isEmpty() && disabledEntries.isEmpty() && currentBundles.isNullOrEmpty()) {
                        Text("没有匹配的插件或插件包", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
                    }
                    if (enabledEntries.isNotEmpty()) {
                        RealPluginSection(
                            title = "已启用（${enabledEntries.size}）",
                            items = enabledEntries.take(enabledLimit),
                            total = enabledEntries.size,
                            onMore = { enabledLimit = minOf(enabledLimit + 40, enabledEntries.size) },
                            busyIds = pluginActionBusy,
                            onToggle = { togglePlugin(it) },
                        )
                    }
                    if (disabledEntries.isNotEmpty()) {
                        RealPluginSection(
                            title = "未启用（${disabledEntries.size}）",
                            items = disabledEntries.take(disabledLimit),
                            total = disabledEntries.size,
                            onMore = { disabledLimit = minOf(disabledLimit + 40, disabledEntries.size) },
                            busyIds = pluginActionBusy,
                            onToggle = { togglePlugin(it) },
                        )
                    }
                }
            }
        }
        SidebarOpener(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 11.dp),
            onClick = { onStateChange(state.toggleSidebar()) },
        )
    }
    if (addOpen) {
        PluginInstallDialog(
            spec = addSpec,
            onSpecChange = { addSpec = it },
            enabled = addEnabled,
            onEnabledChange = { addEnabled = it },
            saveExact = addExact,
            onSaveExactChange = { addExact = it },
            registry = addRegistry,
            onRegistryChange = { addRegistry = it },
            approvedBuilds = addApproved,
            onApprovedBuildsChange = { addApproved = it },
            busy = addBusy,
            message = addMessage,
            onDismiss = {
                if (addBusy) {
                    addMessage = "已取消安装。"
                    addJob?.cancel()
                } else {
                    addOpen = false
                }
            },
            onConfirm = { installBundle() },
        )
    }
    val removing = removeTarget
    if (removing != null) {
        Dialog(onDismissRequest = {
            if (removeBusy) {
                removeMessage = "已取消移除。"
                removeJob?.cancel()
            } else {
                removeTarget = null
            }
        }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DshColors.bgLayer2)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text("移除插件包？", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Text(removing.name, color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(4.dp))
                Text("将通过 pnpm 卸载此依赖并刷新当前 profile。", color = DshColors.labelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                if (removeMessage != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(removeMessage.orEmpty(), color = DshColors.accent, fontSize = 12.sp, lineHeight = 18.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        Modifier.clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button) {
                            if (removeBusy) {
                                removeMessage = "已取消移除。"
                                removeJob?.cancel()
                            } else {
                                removeTarget = null
                            }
                        }.padding(10.dp),
                    ) {
                        Text(if (removeBusy) "取消移除" else "取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(DshColors.error)
                            .clickable(role = Role.Button, enabled = !removeBusy) { removeBundle(removing) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text("移除", color = Color.White, fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun PluginInstallDialog(
    spec: String,
    onSpecChange: (String) -> Unit,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    saveExact: Boolean,
    onSaveExactChange: (Boolean) -> Unit,
    registry: String,
    onRegistryChange: (String) -> Unit,
    approvedBuilds: String,
    onApprovedBuildsChange: (String) -> Unit,
    busy: Boolean,
    message: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = { onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DshColors.bgLayer2)
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text("安装插件包", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text(
                "输入 npm 包名或本地路径（例如 @scope/dsh-plugin）。服务器会用 pnpm 安装到当前 profile。",
                color = DshColors.labelSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (spec.isEmpty()) {
                    Text("包名或本地路径", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 18.sp)
                }
                BasicTextField(
                    value = spec,
                    onValueChange = onSpecChange,
                    singleLine = true,
                    enabled = !busy,
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (message != null) {
                Spacer(Modifier.height(8.dp))
                Text(message, color = DshColors.accent, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .toggleable(value = enabled, enabled = !busy, role = Role.Checkbox) { onEnabledChange(it) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (enabled) DshColors.buttonPrimaryFill else DshColors.bgLayer3)
                        .border(1.dp, DshColors.borderL3, RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (enabled) {
                        Text("✓", color = DshColors.buttonPrimaryText, fontSize = 12.sp, lineHeight = 14.sp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "安装后启用：" + if (enabled) "是" else "否",
                    color = DshColors.labelPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .toggleable(value = saveExact, enabled = !busy, role = Role.Checkbox) { onSaveExactChange(it) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (saveExact) DshColors.buttonPrimaryFill else DshColors.bgLayer3)
                        .border(1.dp, DshColors.borderL3, RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (saveExact) {
                        Text("✓", color = DshColors.buttonPrimaryText, fontSize = 12.sp, lineHeight = 14.sp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "保存精确版本：" + if (saveExact) "是" else "否",
                    color = DshColors.labelPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (registry.isEmpty()) {
                    Text("Registry（可选，默认用配置源）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 16.sp)
                }
                BasicTextField(
                    value = registry,
                    onValueChange = onRegistryChange,
                    singleLine = true,
                    enabled = !busy,
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 12.sp, lineHeight = 16.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (approvedBuilds.isEmpty()) {
                    Text("批准构建脚本（可选，逗号分隔包名）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 16.sp)
                }
                BasicTextField(
                    value = approvedBuilds,
                    onValueChange = onApprovedBuildsChange,
                    singleLine = true,
                    enabled = !busy,
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 12.sp, lineHeight = 16.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(Modifier.clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button, onClick = onDismiss).padding(10.dp)) {
                    Text(if (busy) "取消安装" else "取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(DshColors.buttonPrimaryFill)
                        .clickable(role = Role.Button, enabled = !busy, onClick = onConfirm)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text("安装", color = DshColors.buttonPrimaryText, fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun PluginsHeader(onRefresh: () -> Unit = {}, onAdd: () -> Unit = {}, onHelp: () -> Unit = {}) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp).heightIn(min = 80.dp)) {
        Column(Modifier.align(Alignment.TopStart).padding(top = 28.dp)) {
            Text("插件", color = DshColors.labelPrimary, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("安装、启用和配置插件", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(20.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onHelp), contentAlignment = Alignment.Center) {
                    Icon(
                        DshIcons.questionOutlineRegular,
                        contentDescription = "插件说明",
                        tint = DshColors.labelCaption,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onRefresh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = "刷新", tint = DshColors.labelPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(16.dp))
            Row(
                modifier = Modifier.height(32.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.buttonPrimaryFill),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(32.dp).clickable(role = Role.Button, onClick = onAdd), contentAlignment = Alignment.Center) {
                    Icon(
                        DshIcons.plusOutlineMedium,
                        contentDescription = "添加插件",
        tint = DshColors.buttonPrimaryText,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Box(modifier = Modifier.width(0.5.dp).height(32.dp).background(Color.Black.copy(alpha = 0.14f)))
                Box(modifier = Modifier.size(32.dp).clickable(role = Role.Button, onClick = onAdd), contentAlignment = Alignment.Center) {
                    Icon(
                        DshIcons.chevronDownOutlineRegular,
                        contentDescription = "选择添加插件方式",
        tint = DshColors.buttonPrimaryText,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RealPluginBundleRow(
    bundle: DshPluginBundle,
    pending: Boolean = false,
    onToggle: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(58.dp).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("包", color = DshColors.labelSecondary, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                bundle.name,
                color = DshColors.labelPrimary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                bundle.description.ifBlank { bundle.version.ifBlank { "—" } },
                color = DshColors.labelTertiary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            (if (bundle.enabled) "已启用" else "未启用") +
                (if (bundle.installed) " · 已安装" else "") +
                (if (bundle.optional) " · 可选" else ""),
            color = DshColors.labelCaption,
            fontSize = 9.sp,
            lineHeight = 12.sp,
        )
        if (onRemove != null) {
            Spacer(Modifier.width(4.dp))
            Text(
                "移除",
                color = DshColors.accent,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(role = Role.Button, enabled = !pending, onClick = onRemove)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (bundle.enabled) DshColors.buttonPrimaryFill else DshColors.borderL3)
                .toggleable(value = bundle.enabled, enabled = !pending, role = Role.Switch) { onToggle?.invoke() },
            contentAlignment = if (bundle.enabled) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            if (pending) {
                Text("…", color = DshColors.buttonPrimaryText, fontSize = 10.sp)
            } else {
                Box(
                    modifier = Modifier
                        .padding(2.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (bundle.enabled) DshColors.buttonPrimaryText else DshColors.switchThumb),
                )
            }
        }
    }
}

@Composable
private fun RealPluginSection(
    title: String,
    items: List<DshPluginInfo>,
    total: Int,
    onMore: () -> Unit,
    busyIds: Set<String>,
    onToggle: (DshPluginInfo) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            title,
            color = DshColors.labelPrimary,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items.forEach { info ->
                RealPluginRow(info, pending = info.entryId in busyIds, onToggle = { onToggle(info) })
            }
        }
        if (items.size < total) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onMore),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "显示更多（还有 ${total - items.size} 项）",
                    color = DshColors.accent,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

@Composable
private fun RealPluginRow(
    info: DshPluginInfo,
    pending: Boolean = false,
    onToggle: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(58.dp).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                info.title.take(1).ifBlank { "?" },
                color = DshColors.labelSecondary,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                info.title,
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                info.description,
                color = DshColors.labelTertiary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val phase = info.fiberPhase
        val readOnly = !info.readOnlyReason.isNullOrBlank()
        if (readOnly) {
            Spacer(Modifier.width(4.dp))
            Text(
                pluginReadOnlyLabel(info.readOnlyReason),
                color = DshColors.labelCaption,
                fontSize = 9.sp,
                lineHeight = 12.sp,
            )
        }
        if (!phase.isNullOrBlank()) {
            Spacer(Modifier.width(4.dp))
            Text(phase, color = DshColors.labelCaption, fontSize = 9.sp, lineHeight = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (info.enabled) DshColors.buttonPrimaryFill else DshColors.borderL3)
                .toggleable(value = info.enabled, enabled = !pending && !readOnly, role = Role.Switch) { onToggle?.invoke() },
            contentAlignment = if (info.enabled) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            if (pending) {
                Text("…", color = DshColors.buttonPrimaryText, fontSize = 10.sp)
            } else if (readOnly) {
                Text("锁", color = DshColors.labelSecondary, fontSize = 10.sp, lineHeight = 12.sp)
            } else {
                Box(
                    modifier = Modifier
                        .padding(2.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (info.enabled) DshColors.buttonPrimaryText else DshColors.switchThumb),
                )
            }
        }
    }
}

@Composable
private fun PluginSection(
    title: String,
    items: List<PluginEntry>,
    switches: Set<String>,
    onToggle: (String) -> Unit,
    showMore: Boolean = false,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(if (showMore) 28.dp else 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            if (showMore) {
                Row(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button) {}
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("更多", color = DshColors.labelSecondary, fontSize = 14.sp, lineHeight = 22.sp)
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        DshIcons.chevronDownOutlineRegular,
                        contentDescription = null,
                        tint = DshColors.labelSecondary,
                        modifier = Modifier.size(14.dp).graphicsLayer { rotationZ = -90f },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items.forEach { item ->
                PluginRow(
                    item = item,
                    isOn = item.title in switches,
                    onToggle = { onToggle(item.title) },
                )
            }
        }
    }
}

@Composable
private fun PluginRow(item: PluginEntry, isOn: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(66.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, DshColors.borderL3, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                item.icon,
                contentDescription = null,
                tint = DshColors.labelSecondary,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title,
                    color = DshColors.labelPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.experimental) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .height(18.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(DshColors.accent.copy(alpha = 0.1f))
                            .padding(horizontal = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("实验性", color = DshColors.accent, fontSize = 10.sp, lineHeight = 10.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                item.description,
                color = DshColors.labelTertiary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (item.hasSwitch) {
            Spacer(Modifier.width(36.dp))
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(999.dp))
            .background(if (isOn) DshColors.buttonPrimaryFill else DshColors.borderL3)
                    .toggleable(value = isOn, role = Role.Switch) { onToggle() },
                contentAlignment = if (isOn) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .padding(2.dp)
                        .size(16.dp)
                        .clip(CircleShape)
            .background(if (isOn) DshColors.buttonPrimaryText else DshColors.switchThumb),
                )
            }
        } else {
            Spacer(Modifier.width(14.dp))
        }
    }
}
