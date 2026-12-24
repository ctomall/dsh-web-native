package dev.dsh.webnative.ui.panels

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Xml
import android.graphics.Canvas
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloseFullscreen
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.dsh.webnative.ui.chat.ChatUiState
import dev.dsh.webnative.data.DshApiClient
import dev.dsh.webnative.data.DshConnection
import dev.dsh.webnative.data.DshWorkspaceEntry
import dev.dsh.webnative.data.DshWorkspaceSearchResult
import dev.dsh.webnative.data.DshTerminalClient
import dev.dsh.webnative.data.DshTerminalInfo
import dev.dsh.webnative.data.DshTerminalWatchClient
import dev.dsh.webnative.data.DshWorkspaceChangesClient
import dev.dsh.webnative.data.terminalPlainText
import dev.dsh.webnative.ui.icons.DshIcons
import dev.dsh.webnative.ui.theme.DshColors
import dev.dsh.webnative.ui.theme.DshThemePreference
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import java.io.ByteArrayInputStream
import java.io.File
import java.util.UUID
import java.util.zip.ZipInputStream
import org.xmlpull.v1.XmlPullParser

private val RightCardBackground: Color get() = DshColors.bgLayer1
private val RightCardBorder: Color get() = DshColors.borderL3
private val ToolOrange = Color(0xFFE6A23C)
private const val FILE_PREVIEW_PAGE_LINES = 200

/**
 * Full-screen mobile right-sidebar start panel, measured from the live web
 * (`right-sidebar-metrics.json`): 开始 header, compass, 工作区文件 / 新建终端 /
 * 更多工具 entry cards. The deeper file browser / terminal views are not built yet.
 */
@Composable
fun RightSidebarContent(
    state: ChatUiState,
    connection: DshConnection? = null,
    onStateChange: (ChatUiState) -> Unit,
) {
    var moreToolsOpen by remember { mutableStateOf(false) }
    var browserOpen by remember { mutableStateOf(false) }
    var terminalOpen by remember { mutableStateOf(false) }
    var terminalAttachId by remember { mutableStateOf<String?>(null) }
    var runningTerminals by remember { mutableStateOf<List<DshTerminalInfo>>(emptyList()) }
    var terminalListError by remember { mutableStateOf<String?>(null) }
    var terminalFilter by remember { mutableStateOf(0) }
    val startScopeId = state.selectedSessionId
    LaunchedEffect(startScopeId, connection, terminalOpen, browserOpen) {
        if (terminalOpen || browserOpen) return@LaunchedEffect
        if (connection == null || startScopeId.isNullOrBlank()) {
            runningTerminals = emptyList()
            return@LaunchedEffect
        }
        try {
            runningTerminals = DshApiClient(connection).terminalList(startScopeId)
            terminalListError = null
            Log.i(
                "DshTerminal",
                "terminal/list ok: count=${runningTerminals.size} " +
                    runningTerminals.joinToString(",") { "${it.id.take(8)}:${it.state}" },
            )
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            terminalListError = t.message
            Log.w("DshTerminal", "terminal/list failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
    // terminal/watch: the Host pushes the whole terminal set on create/remove/state change.
    LaunchedEffect(startScopeId, connection, terminalOpen, browserOpen) {
        if (terminalOpen || browserOpen) return@LaunchedEffect
        if (connection == null || startScopeId.isNullOrBlank()) return@LaunchedEffect
        val watcher = DshTerminalWatchClient(connection, startScopeId)
        try {
            watcher.connect()
            Log.i("DshTerminalWatch", "watch open session=$startScopeId")
            for (ignored in watcher.events) {
                try {
                    val list = DshApiClient(connection).terminalList(startScopeId)
                    runningTerminals = list
                    terminalListError = null
                    Log.i(
                        "DshTerminalWatch",
                        "terminal/watch refresh: count=${list.size} " +
                            list.joinToString(",") { "${it.id.take(8)}:${it.state}:${it.exitCode}" },
                    )
                } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                    terminalListError = t.message
                    Log.w("DshTerminalWatch", "terminal/list after watch failed: ${t.message}")
                }
            }
        } finally {
            watcher.close()
        }
    }
    if (browserOpen) {
        WorkspaceFilesPanel(
            state = state,
            connection = connection,
            onCloseTab = { browserOpen = false },
            onCloseSidebar = { onStateChange(state.openChat()) },
            onNewTab = { browserOpen = false },
        )
        return
    }
    if (terminalOpen) {
        TerminalPanel(
            state = state,
            connection = connection,
            initialTerminalId = terminalAttachId,
            onCloseTab = { terminalOpen = false; terminalAttachId = null },
            onCloseSidebar = { onStateChange(state.openChat()) },
            onNewTab = { terminalOpen = false },
        )
        return
    }
    Box(Modifier.fillMaxSize().background(DshColors.bgBase)) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(38.dp)) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp).height(28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Explore,
                        contentDescription = null,
                        tint = DshColors.labelPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("开始", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.2.sp)
                }
                Row(
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RightTopButton(Icons.Outlined.CloseFullscreen, "退出全屏") { onStateChange(state.openChat()) }
                    Spacer(Modifier.width(4.dp))
                    RightTopButton(DshIcons.panelLeftOutlineRegular, "收起右侧边栏") { onStateChange(state.openChat()) }
                }
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(216.dp))
                Icon(
                    Icons.Outlined.Explore,
                    contentDescription = null,
                    tint = DshColors.labelCaption.copy(alpha = 0.6f),
                    modifier = Modifier.size(46.dp),
                )
                Spacer(Modifier.height(30.dp))
                RightToolCard(
                    title = "工作区文件",
                    subtitle = "浏览会话工作区的文件",
                    icon = Icons.Outlined.Folder,
                    tint = ToolOrange,
                    height = 68.dp,
                ) {
                    moreToolsOpen = false
                    browserOpen = true
                }
                Spacer(Modifier.height(15.dp))
                RightToolCard(
                    title = "新建终端",
                    subtitle = "在会话工作区运行命令",
                    icon = DshIcons.terminalOutlineRegular,
                    tint = DshColors.accent,
                    height = 66.dp,
                    trailingChevron = true,
                ) {
                    moreToolsOpen = false
                    terminalAttachId = null
                    terminalOpen = true
                }
                if (runningTerminals.isNotEmpty()) {
                    val endedCount = runningTerminals.count { it.state != "running" }
                    val runningCount = runningTerminals.size - endedCount
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "继续已有终端（${runningTerminals.size}）",
                        color = DshColors.labelTertiary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    ) {
                        listOf(0 to "全部 ${runningTerminals.size}", 1 to "运行中 $runningCount", 2 to "已结束 $endedCount").forEach { (index, label) ->
                            Box(
                                modifier = Modifier
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (terminalFilter == index) DshColors.accent else DshColors.bgLayer3)
                                    .selectable(
                                        selected = terminalFilter == index,
                                        role = Role.Tab,
                                    ) { terminalFilter = index }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    label,
                                    color = if (terminalFilter == index) Color.White else DshColors.labelPrimary,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    val shownTerminals = runningTerminals.filter { term ->
                        when (terminalFilter) {
                            1 -> term.state == "running"
                            2 -> term.state != "running"
                            else -> true
                        }
                    }
                    if (shownTerminals.isEmpty()) {
                        Text(
                            if (terminalFilter == 1) "没有运行中的终端" else "没有已结束的终端",
                            color = DshColors.labelTertiary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        )
                    }
                    shownTerminals.take(3).forEach { term ->
                        RightToolCard(
                            title = term.title.ifBlank { "终端 ${term.id.take(8)}" },
                            subtitle = "${term.state} · ${term.id.take(8)}" + (term.exitCode?.let { " · 退出码 $it" } ?: ""),
                            icon = DshIcons.terminalOutlineRegular,
                            tint = DshColors.accent,
                            height = 56.dp,
                            trailingChevron = true,
                        ) {
                            moreToolsOpen = false
                            terminalAttachId = term.id
                            terminalOpen = true
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
                Spacer(Modifier.height(15.dp))
                RightToolCard(
                    title = "更多工具",
                    subtitle = null,
                    icon = DshIcons.appsAddOutlineRegular,
                    tint = DshColors.labelTertiary,
                    height = 56.dp,
                ) { moreToolsOpen = !moreToolsOpen }
                if (moreToolsOpen) {
                    Spacer(Modifier.height(4.dp))
                    MoreToolsSubmenu(
                        onBrowsePlugins = { onStateChange(state.openPlugins()) },
                        onCreatePlugin = {
                            onStateChange(state.openHome().withDraft("帮我创建一个 DSH 插件"))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreToolsSubmenu(
    onBrowsePlugins: () -> Unit,
    onCreatePlugin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(RightCardBackground)
            .border(1.dp, RightCardBorder, RoundedCornerShape(16.dp))
            .padding(4.dp),
    ) {
        MoreToolsRow("浏览更多插件", DshIcons.pluginPinwheelOutlineRegular, onBrowsePlugins)
        MoreToolsRow("创建你的插件", DshIcons.plusOutlineMedium, onCreatePlugin)
    }
}

@Composable
private fun MoreToolsRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = DshColors.labelPrimary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun WorkspaceFilesPanel(
    state: ChatUiState,
    connection: DshConnection?,
    onCloseTab: () -> Unit,
    onCloseSidebar: () -> Unit,
    onNewTab: () -> Unit,
) {
    var path by remember { mutableStateOf("") }
    var refreshKey by remember { mutableStateOf(0) }
    var entries by remember { mutableStateOf<List<DshWorkspaceEntry>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var previewPath by remember { mutableStateOf<String?>(null) }
    var fileTabs by remember { mutableStateOf<List<String>>(emptyList()) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<DshWorkspaceSearchResult?>(null) }
    var searchLoading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    val scopeId = state.selectedSessionId
    var fileTiffPages by remember(scopeId) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    fun openFileTab(filePath: String) {
        if (filePath.isBlank()) return
        if (filePath !in fileTabs) fileTabs = fileTabs + filePath
        previewPath = filePath
    }
    if (previewPath != null) {
        WorkspaceFilePreview(
            scopeId = scopeId,
            connection = connection,
            path = previewPath.orEmpty(),
            initialTiffPageIndex = fileTiffPages[previewPath.orEmpty()] ?: 0,
            onTiffPageIndexChange = { index ->
                val key = previewPath.orEmpty()
                if ((fileTiffPages[key] ?: 0) != index) {
                    fileTiffPages = if (index <= 0) {
                        fileTiffPages - key
                    } else {
                        fileTiffPages + (key to index)
                    }
                }
            },
            tabs = fileTabs,
            onSelectTab = { previewPath = it },
            onCloseTab = { closing ->
                val remaining = fileTabs.filterNot { it == closing }
                fileTabs = remaining
                fileTiffPages = fileTiffPages - closing
                if (previewPath == closing) previewPath = remaining.lastOrNull()
            },
            onBack = { previewPath = null },
        )
        return
    }
    LaunchedEffect(scopeId, path, refreshKey) {
        if (connection == null || scopeId.isNullOrBlank()) {
            entries = emptyList()
            loading = false
            error = "未连接 DSH"
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            entries = DshApiClient(connection).workspaceFilesList(
                scopeId,
                path.ifBlank { "." },
            )
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            entries = emptyList()
            error = t.message ?: "读取文件失败"
        }
        loading = false
    }
    // workspaceFiles/changes: a directory watch fires when a direct child is
    // added/removed/changed; bump refreshKey to re-run the listing effect.
    LaunchedEffect(scopeId, path, connection) {
        val conn = connection ?: return@LaunchedEffect
        val scope = scopeId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val target = path.ifBlank { "." }
        val watcher = DshWorkspaceChangesClient(conn, scope, target)
        try {
            watcher.connect()
            Log.i("DshFilesWatch", "watch open: $target")
            for (value in watcher.events) {
                when (value.optString("kind")) {
                    "ready" -> Log.i("DshFilesWatch", "watch ready: $target")
                    "change" -> {
                        Log.i("DshFilesWatch", "change -> refresh list: $target")
                        refreshKey += 1
                    }
                }
            }
        } catch (t: kotlinx.coroutines.CancellationException) {
            throw t
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshFilesWatch", "watch failed: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            watcher.close()
        }
    }
    LaunchedEffect(scopeId, searchOpen, searchQuery, refreshKey) {
        val query = searchQuery.trim()
        if (!searchOpen || query.isEmpty()) {
            searchResult = null
            searchError = null
            searchLoading = false
            return@LaunchedEffect
        }
        if (connection == null || scopeId.isNullOrBlank()) {
            searchError = "未连接 DSH"
            searchLoading = false
            return@LaunchedEffect
        }
        delay(250)
        searchLoading = true
        searchError = null
        try {
            val result = DshApiClient(connection).workspaceFilesSearch(scopeId, query)
            searchResult = result
            Log.i(
                "DshWorkspace",
                "file search ok matches=${result.matches.size} truncated=${result.truncated} incomplete=${result.incomplete}",
            )
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            searchResult = null
            searchError = t.message ?: "搜索失败"
        }
        searchLoading = false
    }
    val cwd = state.sessions.firstOrNull { it.sessionId == scopeId }?.cwd.orEmpty()
    val fullPath = when {
        cwd.isBlank() -> path
        path.isBlank() -> cwd
        else -> cwd.trimEnd('\\') + "\\" + path.replace('/', '\\')
    }
    val shownPath = if (fullPath.length > 44) "…" + fullPath.takeLast(43) else fullPath
    Column(Modifier.fillMaxSize().background(DshColors.bgBase)) {
        Box(Modifier.fillMaxWidth().height(38.dp)) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .width(80.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DshColors.bgLayer2)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Folder, contentDescription = null, tint = ToolOrange, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("文件", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.2.sp)
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(14.dp).clickable(role = Role.Button, onClick = onCloseTab), contentAlignment = Alignment.Center) {
                        Icon(
                            DshIcons.plusOutlineMedium,
                            contentDescription = "关闭文件标签",
                            tint = DshColors.labelSecondary,
                            modifier = Modifier.size(10.dp).graphicsLayer { rotationZ = 45f },
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onNewTab), contentAlignment = Alignment.Center) {
                    Icon(DshIcons.plusOutlineMedium, contentDescription = "新建标签页", tint = DshColors.labelSecondary, modifier = Modifier.size(16.dp))
                }
            }
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RightTopButton(Icons.Outlined.CloseFullscreen, "退出全屏") { onCloseSidebar() }
                Spacer(Modifier.width(4.dp))
                RightTopButton(DshIcons.panelLeftOutlineRegular, "收起右侧边栏") { onCloseSidebar() }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(38.dp).padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                shownPath.ifBlank { "工作区" },
                color = DshColors.labelPrimary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clickable(role = Role.Button, enabled = path.isNotBlank()) {
                        val i = path.lastIndexOf('/')
                        path = if (i >= 0) path.substring(0, i) else ""
                    },
            )
            WorkspaceFileIcon(Icons.Outlined.Refresh, "刷新") { refreshKey++ }
            WorkspaceFileIcon(
                DshIcons.searchOutlineRegular,
                if (searchOpen) "关闭文件搜索" else "搜索文件",
            ) {
                searchOpen = !searchOpen
                if (!searchOpen) searchQuery = ""
            }
        }
        if (searchOpen) {
            Row(
                modifier = Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DshIcons.searchOutlineRegular, contentDescription = null, tint = DshColors.labelSecondary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text("搜索工作区文件…", color = DshColors.labelCaption, fontSize = 13.sp, lineHeight = 19.5.sp)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 19.5.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier.size(20.dp).clickable(role = Role.Button) { searchQuery = "" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            DshIcons.plusOutlineMedium,
                            contentDescription = "清空文件搜索",
                            tint = DshColors.labelSecondary,
                            modifier = Modifier.size(10.dp).graphicsLayer { rotationZ = 45f },
                        )
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(DshColors.borderL3))
        }
        when {
            searchOpen && searchQuery.isNotBlank() && searchLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("正在搜索文件…", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
            }
            searchOpen && searchQuery.isNotBlank() && searchError != null -> Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "搜索失败：${describeFilePreviewError(searchError.orEmpty())}",
                    color = DshColors.labelTertiary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                if (connection != null && !scopeId.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "点此重试",
                        color = DshColors.accent,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(role = Role.Button) { refreshKey += 1 }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            searchOpen && searchQuery.isNotBlank() && searchResult == null -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("正在搜索文件…", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
            }
            searchOpen && searchQuery.isNotBlank() && searchResult != null && searchResult!!.matches.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("没有匹配的文件", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
            }
            searchOpen && searchQuery.isNotBlank() && searchResult != null -> LazyColumn(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp)) {
                val result = searchResult!!
                if (result.truncated || result.incomplete) {
                    item {
                        Text(
                            if (result.truncated) "结果已截断，请缩小搜索范围" else "部分目录未能搜索，结果可能不完整",
                            color = DshColors.labelTertiary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        )
                    }
                }
                items(searchResult!!.matches, key = { it.path }) { match ->
                    WorkspaceEntryRow(DshWorkspaceEntry(match.path, match.type, null)) {
                        searchOpen = false
                        searchQuery = ""
                        if (match.type == "directory") path = match.path else openFileTab(match.path)
                    }
                }
            }
            loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("正在加载文件…", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
            }
            error != null -> Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "加载文件失败：${describeFilePreviewError(error.orEmpty())}",
                    color = DshColors.labelTertiary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                if (connection != null && !scopeId.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "点此重试",
                        color = DshColors.accent,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(role = Role.Button) { refreshKey += 1 }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            entries.isNullOrEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("这个目录是空的", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
            }
            else -> LazyColumn(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp)) {
                items(entries.orEmpty(), key = { it.name }) { entry ->
                    WorkspaceEntryRow(entry) {
                        if (entry.type == "directory") {
                            path = if (path.isBlank()) entry.name else "$path/${entry.name}"
                        } else {
                            openFileTab(if (path.isBlank()) entry.name else "$path/${entry.name}")
                        }
                    }
                }
            }
        }
    }
}

private fun decodeSvgBitmap(bytes: ByteArray): Bitmap? {
    return try {
        val text = String(bytes, Charsets.UTF_8)
        val svg = com.caverock.androidsvg.SVG.getFromString(text)
        val dw = svg.documentWidth
        val dh = svg.documentHeight
        val w = if (dw > 0f && dw.isFinite()) dw.toInt().coerceIn(1, 2048) else 512
        val h = if (dh > 0f && dh.isFinite()) dh.toInt().coerceIn(1, 2048) else (w * 3 / 4).coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        svg.setDocumentWidth(w.toFloat())
        svg.setDocumentHeight(h.toFloat())
        svg.renderToCanvas(canvas)
        Log.i("DshFiles", "svg decoded: ${w}x$h")
        bitmap
    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
        Log.w("DshFiles", "svg decode failed: ${t.javaClass.simpleName}: ${t.message}")
        null
    }
}

@Composable
private fun WorkspaceFilePreview(
    scopeId: String?,
    connection: DshConnection?,
    path: String,
    initialTiffPageIndex: Int,
    onTiffPageIndexChange: (Int) -> Unit,
    tabs: List<String>,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onBack: () -> Unit,
) {
    val previewKind = filePreviewKind(path)
    var loadedText by remember(path) { mutableStateOf("") }
    var eof by remember(path) { mutableStateOf(true) }
    var nextOffset by remember(path) { mutableStateOf(1) }
    var loading by remember(path) { mutableStateOf(true) }
    var error by remember(path) { mutableStateOf<String?>(null) }
    var moreLoading by remember(path) { mutableStateOf(false) }
    var moreError by remember(path) { mutableStateOf<String?>(null) }
    var imageBitmap by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    var imageMeta by remember(path) { mutableStateOf<String?>(null) }
    var tiffPageIndex by remember(scopeId, path) { mutableStateOf(initialTiffPageIndex.coerceAtLeast(0)) }
    var tiffPageCount by remember(scopeId, path) { mutableStateOf(1) }
    var tiffBytes by remember(scopeId, path) { mutableStateOf<ByteArray?>(null) }
    var tiffTotalBytes by remember(scopeId, path) { mutableStateOf<Long?>(null) }
    var tiffCacheReload by remember(scopeId, path) { mutableStateOf(-1) }
    var pdfPages by remember(path) { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var watchReload by remember(path) { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val previewContext = LocalContext.current
    LaunchedEffect(tiffPageIndex) { onTiffPageIndexChange(tiffPageIndex) }
    LaunchedEffect(scopeId, path, watchReload, tiffPageIndex) {
        if (connection == null || scopeId.isNullOrBlank()) {
            loading = false
            error = "未连接 DSH"
        } else {
            loading = true
            error = null
        }
        if (connection == null || scopeId.isNullOrBlank()) {
            // The disconnected state above is already terminal.
        } else if (previewKind == FilePreviewKind.Image || previewKind == FilePreviewKind.Svg) {
            try {
                val isTiff = previewKind == FilePreviewKind.Image &&
                    path.substringAfterLast('.').lowercase() in setOf("tif", "tiff")
                val useCachedTiff = isTiff &&
                    tiffBytes != null && tiffCacheReload == watchReload
                val bytes: ByteArray
                val totalBytes: Long?
                if (useCachedTiff) {
                    bytes = tiffBytes!!
                    totalBytes = tiffTotalBytes
                } else {
                    val file = DshApiClient(connection).workspaceFilesReadBytes(scopeId, path)
                    bytes = file.data
                    totalBytes = file.totalBytes
                    if (isTiff) {
                        tiffBytes = bytes
                        tiffTotalBytes = totalBytes
                        tiffCacheReload = watchReload
                    }
                }
                val bitmap = if (previewKind == FilePreviewKind.Svg) {
                    decodeSvgBitmap(bytes)
                } else {
                    val decodedImage = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    var decodedTiff: TiffImage? = null
                    if (isTiff) {
                        val result = decodeTiffPageOrFirst(bytes, tiffPageIndex)
                        if (result != null) {
                            if (result.pageIndex != tiffPageIndex) tiffPageIndex = result.pageIndex
                            decodedTiff = result.image
                        }
                    }
                    decodedImage ?: decodedTiff?.let { tiff ->
                        tiffPageCount = tiff.pageCount
                        Bitmap.createBitmap(tiff.pixels, tiff.width, tiff.height, Bitmap.Config.ARGB_8888)
                    }
                }
                if (bitmap == null) {
                    error = if (previewKind == FilePreviewKind.Svg) "无法解析 SVG" else "无法解码图片"
                } else {
                    imageBitmap = bitmap.asImageBitmap()
                    val pageNote = if (tiffPageCount > 1) " · 共${tiffPageCount}页 · 第${tiffPageIndex + 1}/${tiffPageCount}页" else ""
                    imageMeta = "${totalBytes ?: bytes.size.toLong()} 字节 · ${bitmap.width}×${bitmap.height}$pageNote"
                }
                Log.i("DshFiles", "workspaceFiles/readBytes ok: $path bytes=${bytes.size}${if (useCachedTiff) " cachedTiffPage" else ""}")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                error = t.message ?: "读取图片失败"
                Log.w("DshFiles", "workspaceFiles/readBytes failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            loading = false
        } else if (previewKind == FilePreviewKind.Pdf) {
            try {
                val file = DshApiClient(connection).workspaceFilesReadBytes(scopeId, path)
                if (file.data.isEmpty()) throw IllegalStateException("空 PDF")
                val tempFile = File(previewContext.cacheDir, "dsh-pdf-${path.hashCode()}.pdf")
                tempFile.writeBytes(file.data)
                val pages = mutableListOf<ImageBitmap>()
                var pageCount = 0
                ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        pageCount = renderer.pageCount
                        val limit = minOf(pageCount, 10)
                        for (index in 0 until limit) {
                            renderer.openPage(index).use { page ->
                                val width = (page.width * 1.5f).toInt().coerceAtLeast(1)
                                val height = (page.height * 1.5f).toInt().coerceAtLeast(1)
                                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                                bitmap.eraseColor(android.graphics.Color.WHITE)
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                pages += bitmap.asImageBitmap()
                            }
                        }
                    }
                }
                pdfPages = pages
                imageMeta = "PDF $pageCount 页 · 显示前 ${pages.size} 页 · ${file.totalBytes ?: file.data.size.toLong()} 字节"
                Log.i("DshFiles", "workspaceFiles/readBytes pdf ok: $path bytes=${file.data.size} pages=$pageCount rendered=${pages.size}")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                error = t.message ?: "读取 PDF 失败"
                Log.w("DshFiles", "pdf preview failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            loading = false
        } else if (previewKind == FilePreviewKind.Docx) {
            try {
                val file = DshApiClient(connection).workspaceFilesReadBytes(scopeId, path)
                var documentBytes: ByteArray? = null
                var commentsBytes: ByteArray? = null
                var footnotesBytes: ByteArray? = null
                var endnotesBytes: ByteArray? = null
                var documentRelsBytes: ByteArray? = null
                val headerParts = mutableListOf<Pair<String, ByteArray>>()
                val footerParts = mutableListOf<Pair<String, ByteArray>>()
                ZipInputStream(ByteArrayInputStream(file.data)).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        val entryName = entry.name.replace('\\', '/')
                        when (entryName) {
                            "word/document.xml" -> documentBytes = zip.readBytes()
                            "word/comments.xml" -> commentsBytes = zip.readBytes()
                            "word/footnotes.xml" -> footnotesBytes = zip.readBytes()
                            "word/endnotes.xml" -> endnotesBytes = zip.readBytes()
                            "word/_rels/document.xml.rels" -> documentRelsBytes = zip.readBytes()
                            else -> when {
                                Regex("word/header\\d+\\.xml").matches(entryName) ->
                                    headerParts.add(entryName to zip.readBytes())
                                Regex("word/footer\\d+\\.xml").matches(entryName) ->
                                    footerParts.add(entryName to zip.readBytes())
                            }
                        }
                    }
                }
                documentBytes ?: throw IllegalStateException("DOCX 缺少 word/document.xml")
                val parser = Xml.newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(ByteArrayInputStream(documentBytes), "UTF-8")
                val extracted = StringBuilder()
                val documentHyperlinks = mutableListOf<Pair<String, String>>()
                val documentImageDescriptions = mutableListOf<String>()
                val documentHyperlinkTargets = mutableMapOf<String, String>()
                if (documentRelsBytes != null) {
                    try {
                        val relParser = Xml.newPullParser()
                        relParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                        relParser.setInput(ByteArrayInputStream(documentRelsBytes), "UTF-8")
                        var relEvent = relParser.eventType
                        while (relEvent != XmlPullParser.END_DOCUMENT) {
                            if (relEvent == XmlPullParser.START_TAG && relParser.name?.substringAfter(':') == "Relationship") {
                                val type = relParser.getAttributeValue(null, "Type").orEmpty()
                                val id = relParser.getAttributeValue(null, "Id")
                                val target = relParser.getAttributeValue(null, "Target")
                                if (type.endsWith("/hyperlink") && !id.isNullOrBlank() && !target.isNullOrBlank()) {
                                    documentHyperlinkTargets[id] = target
                                }
                            }
                            relEvent = relParser.next()
                        }
                    } catch (_: Throwable) {
                        // Broken optional document relationships only omit link targets.
                    }
                }
                var activeHyperlinkId = ""
                var activeHyperlinkAnchor = ""
                var hyperlinkText: StringBuilder? = null
                var event = parser.eventType
                var tableDepth = 0
                var rowCells: MutableList<String>? = null
                var cellText: StringBuilder? = null
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG) {
                        when (parser.name.substringAfter(':')) {
                            "tbl" -> tableDepth += 1
                            "tr" -> if (tableDepth == 1) rowCells = mutableListOf()
                            "tc" -> if (tableDepth == 1) cellText = StringBuilder()
                            "t" -> {
                                val text = parser.nextText()
                                if (tableDepth == 1 && cellText != null) cellText?.append(text)
                                else extracted.append(text)
                                hyperlinkText?.append(text)
                                event = parser.eventType
                            }
                            "hyperlink" -> {
                                activeHyperlinkId = ""
                                activeHyperlinkAnchor = ""
                                for (index in 0 until parser.attributeCount) {
                                    val attrName = parser.getAttributeName(index) ?: continue
                                    if (attrName == "r:id" || (attrName != "id" && attrName.endsWith(":id"))) {
                                        activeHyperlinkId = parser.getAttributeValue(index).orEmpty()
                                    }
                                    if (attrName == "anchor" || attrName.endsWith(":anchor")) {
                                        activeHyperlinkAnchor = parser.getAttributeValue(index).orEmpty()
                                    }
                                }
                                hyperlinkText = StringBuilder()
                            }
                            "footnoteReference", "endnoteReference" -> {
                                var noteRefId = ""
                                for (index in 0 until parser.attributeCount) {
                                    val attrName = parser.getAttributeName(index) ?: continue
                                    if (attrName == "id" || attrName.endsWith(":id")) {
                                        noteRefId = parser.getAttributeValue(index).orEmpty()
                                        break
                                    }
                                }
                                if (noteRefId.isNotBlank()) {
                                    val marker = "[$noteRefId]"
                                    if (tableDepth == 1 && cellText != null) cellText?.append(marker)
                                    else extracted.append(marker)
                                }
                            }
                            "commentReference" -> {
                                var commentRefId = ""
                                for (index in 0 until parser.attributeCount) {
                                    val attrName = parser.getAttributeName(index) ?: continue
                                    if (attrName == "id" || attrName.endsWith(":id")) {
                                        commentRefId = parser.getAttributeValue(index).orEmpty()
                                        break
                                    }
                                }
                                if (commentRefId.isNotBlank()) {
                                    val marker = "[批注$commentRefId]"
                                    if (tableDepth == 1 && cellText != null) cellText?.append(marker)
                                    else extracted.append(marker)
                                }
                            }
                            "docPr" -> {
                                val description = parser.getAttributeValue(null, "descr")
                                    ?.takeIf { it.isNotBlank() }
                                    ?: parser.getAttributeValue(null, "title")?.takeIf { it.isNotBlank() }
                                if (description != null) documentImageDescriptions.add(description)
                            }
                            "tab" -> {
                                if (tableDepth == 1 && cellText != null) cellText?.append('\t') else extracted.append('\t')
                                hyperlinkText?.append('\t')
                            }
                            "br", "cr" -> {
                                if (tableDepth == 1 && cellText != null) cellText?.append('\n') else extracted.append('\n')
                                hyperlinkText?.append('\n')
                            }
                        }
                    } else if (event == XmlPullParser.END_TAG) {
                        when (parser.name.substringAfter(':')) {
                            "p" -> if (tableDepth == 1 && cellText != null) {
                                if (cellText.isNotEmpty()) cellText?.append(' ')
                            } else {
                                extracted.append('\n')
                            }
                            "tc" -> if (tableDepth == 1) {
                                rowCells?.add(cellText?.toString().orEmpty().trim().replace('\n', ' '))
                                cellText = null
                            }
                            "tr" -> if (tableDepth == 1) {
                                val line = rowCells.orEmpty().joinToString(" | ").trimEnd(' ', '|')
                                if (line.isNotBlank()) extracted.append(line).append('\n')
                                rowCells = null
                            }
                            "tbl" -> {
                                tableDepth = (tableDepth - 1).coerceAtLeast(0)
                            }
                            "hyperlink" -> {
                                val text = hyperlinkText?.toString().orEmpty().trim()
                                val target = documentHyperlinkTargets[activeHyperlinkId]
                                    ?: activeHyperlinkAnchor.takeIf { it.isNotBlank() }?.let { if (it.startsWith("#")) it else "#$it" }
                                if (text.isNotBlank() && !target.isNullOrBlank()) {
                                    documentHyperlinks.add(text to target)
                                }
                                hyperlinkText = null
                                activeHyperlinkId = ""
                                activeHyperlinkAnchor = ""
                            }
                        }
                    }
                    event = parser.next()
                }
                if (documentHyperlinks.isNotEmpty()) {
                    val base = extracted.toString().trimEnd('\n')
                    extracted.setLength(0)
                    extracted.append(base).append("\n\n—— 超链接 ——\n")
                    documentHyperlinks.forEach { (text, target) ->
                        extracted.append(text).append("：").append(target).append('\n')
                    }
                }
                if (documentImageDescriptions.isNotEmpty()) {
                    val base = extracted.toString().trimEnd('\n')
                    extracted.setLength(0)
                    extracted.append(base).append("\n\n—— 图片说明 ——\n")
                    documentImageDescriptions.forEach { description ->
                        extracted.append(description).append('\n')
                    }
                }
                if (commentsBytes != null) {
                    val mainText = extracted.toString().trimEnd('\n')
                    val commentsParser = Xml.newPullParser()
                    commentsParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    commentsParser.setInput(ByteArrayInputStream(commentsBytes), "UTF-8")
                    var commentsEvent = commentsParser.eventType
                    var inComment = false
                    var author = ""
                    var commentId = ""
                    var commentInitials = ""
                    var commentDate = ""
                    var commentText: StringBuilder? = null
                    val commentsOut = StringBuilder()
                    while (commentsEvent != XmlPullParser.END_DOCUMENT) {
                        val localName = commentsParser.name?.substringAfter(':')
                        if (commentsEvent == XmlPullParser.START_TAG) {
                            when (localName) {
                                "comment" -> {
                                    inComment = true
                                    author = ""
                                    commentId = ""
                                    commentInitials = ""
                                    commentDate = ""
                                    for (index in 0 until commentsParser.attributeCount) {
                                        val attrName = commentsParser.getAttributeName(index) ?: continue
                                        if (attrName == "author" || attrName.endsWith(":author")) {
                                            author = commentsParser.getAttributeValue(index).orEmpty()
                                        }
                                        if (attrName == "id" || attrName.endsWith(":id")) {
                                            commentId = commentsParser.getAttributeValue(index).orEmpty()
                                        }
                                        if (attrName == "initials" || attrName.endsWith(":initials")) {
                                            commentInitials = commentsParser.getAttributeValue(index).orEmpty()
                                        }
                                        if (attrName == "date" || attrName.endsWith(":date")) {
                                            commentDate = commentsParser.getAttributeValue(index).orEmpty()
                                        }
                                    }
                                    commentText = StringBuilder()
                                }
                                "t" -> if (inComment) {
                                    commentText?.append(commentsParser.nextText())
                                    commentsEvent = commentsParser.eventType
                                }
                                "tab" -> if (inComment) commentText?.append('\t')
                                "br", "cr" -> if (inComment) commentText?.append('\n')
                            }
                        } else if (commentsEvent == XmlPullParser.END_TAG) {
                            when (localName) {
                                "p" -> if (inComment && commentText?.isNotEmpty() == true) commentText?.append('\n')
                                "comment" -> {
                                    val text = commentText?.toString().orEmpty().trim().replace('\n', ' ')
                                    if (text.isNotEmpty()) {
                                        if (commentsOut.isNotEmpty()) commentsOut.append('\n')
                                        if (commentId.isNotBlank()) commentsOut.append("[批注").append(commentId).append("] ")
                                        if (author.isNotBlank()) {
                                            commentsOut.append(author)
                                            val metadata = listOf(commentInitials, commentDate).filter { it.isNotBlank() }
                                            if (metadata.isNotEmpty()) commentsOut.append('（').append(metadata.joinToString("，")).append('）')
                                            commentsOut.append('：')
                                        }
                                        commentsOut.append(text)
                                    }
                                    inComment = false
                                    commentText = null
                                }
                            }
                        }
                        commentsEvent = commentsParser.next()
                    }
                    if (commentsOut.isNotEmpty()) {
                        extracted.setLength(0)
                        extracted.append(mainText).append("\n\n—— 批注 ——\n").append(commentsOut)
                    }
                }
                fun appendNoteSection(title: String, bytes: ByteArray?, tag: String) {
                    if (bytes == null) return
                    try {
                        val noteParser = Xml.newPullParser()
                        noteParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                        noteParser.setInput(ByteArrayInputStream(bytes), "UTF-8")
                        var noteEvent = noteParser.eventType
                        var inNote = false
                        var noteValid = true
                        var noteId = ""
                        var noteText: StringBuilder? = null
                        val entries = mutableListOf<Pair<String, String>>()
                        while (noteEvent != XmlPullParser.END_DOCUMENT) {
                            val localName = noteParser.name?.substringAfter(':')
                            if (noteEvent == XmlPullParser.START_TAG) {
                                if (localName == tag) {
                                    noteValid = true
                                    noteId = ""
                                    for (index in 0 until noteParser.attributeCount) {
                                        val attrName = noteParser.getAttributeName(index) ?: continue
                                        if (attrName == "type" || attrName.endsWith(":type")) {
                                            val type = noteParser.getAttributeValue(index).orEmpty()
                                            if (type.isNotBlank() && type != "normal") noteValid = false
                                        }
                                        if (attrName == "id" || attrName.endsWith(":id")) {
                                            noteId = noteParser.getAttributeValue(index).orEmpty()
                                        }
                                    }
                                    inNote = true
                                    noteText = StringBuilder()
                                } else if (inNote) {
                                    when (localName) {
                                        "t" -> {
                                            noteText?.append(noteParser.nextText())
                                            noteEvent = noteParser.eventType
                                        }
                                        "tab" -> noteText?.append('\t')
                                        "br", "cr" -> noteText?.append('\n')
                                    }
                                }
                            } else if (noteEvent == XmlPullParser.END_TAG) {
                                if (localName == "p" && inNote && noteText?.isNotEmpty() == true) {
                                    noteText?.append('\n')
                                } else if (localName == tag && inNote) {
                                    val text = noteText?.toString().orEmpty().trim().replace('\n', ' ')
                                    if (noteValid && text.isNotEmpty()) entries.add(noteId to text)
                                    inNote = false
                                    noteText = null
                                }
                            }
                            noteEvent = noteParser.next()
                        }
                        if (entries.isNotEmpty()) {
                            val base = extracted.toString().trimEnd('\n')
                            extracted.setLength(0)
                            extracted.append(base).append("\n\n—— $title ——\n")
                            entries.forEachIndexed { index, (id, text) ->
                                if (index > 0) extracted.append('\n')
                                if (id.isNotBlank()) extracted.append(id).append(". ")
                                extracted.append(text)
                            }
                        }
                    } catch (_: Throwable) {
                        // A malformed optional notes part must not hide the document text.
                    }
                }
                fun appendHeaderFooter(title: String, parts: List<Pair<String, ByteArray>>) {
                    val texts = mutableListOf<String>()
                    for ((_, bytes) in parts.sortedBy {
                        val file = it.first.substringAfterLast('/')
                        file.removePrefix("header").removePrefix("footer").substringBefore('.').toIntOrNull() ?: Int.MAX_VALUE
                    }) {
                        try {
                            val partParser = Xml.newPullParser()
                            partParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                            partParser.setInput(ByteArrayInputStream(bytes), "UTF-8")
                            var partEvent = partParser.eventType
                            val text = StringBuilder()
                            while (partEvent != XmlPullParser.END_DOCUMENT) {
                                val localName = partParser.name?.substringAfter(':')
                                if (partEvent == XmlPullParser.START_TAG) {
                                    when (localName) {
                                        "t" -> {
                                            text.append(partParser.nextText())
                                            partEvent = partParser.eventType
                                        }
                                        "tab" -> text.append('\t')
                                        "br", "cr" -> text.append('\n')
                                    }
                                } else if (partEvent == XmlPullParser.END_TAG && localName == "p" && text.isNotEmpty()) {
                                    text.append('\n')
                                }
                                partEvent = partParser.next()
                            }
                            val value = text.toString().trim()
                            if (value.isNotEmpty()) texts.add(value)
                        } catch (_: Throwable) {
                            // Optional header/footer XML must not hide the body.
                        }
                    }
                    if (texts.isNotEmpty()) {
                        val base = extracted.toString().trimEnd('\n')
                        extracted.setLength(0)
                        extracted.append(base).append("\n\n—— $title ——\n").append(texts.joinToString("\n"))
                    }
                }
                appendHeaderFooter("页眉", headerParts)
                appendHeaderFooter("页脚", footerParts)
                appendNoteSection("脚注", footnotesBytes, "footnote")
                appendNoteSection("尾注", endnotesBytes, "endnote")
                loadedText = extracted.toString().trimEnd('\n')
                eof = true
                nextOffset = 1
                Log.i("DshFiles", "workspaceFiles/docx preview ok: $path bytes=${file.data.size} chars=${loadedText.length}")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                error = t.message ?: "读取 Word 文档失败"
                Log.w("DshFiles", "docx preview failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            loading = false
        } else if (previewKind == FilePreviewKind.Pptx) {
            try {
                val file = DshApiClient(connection).workspaceFilesReadBytes(scopeId, path)
                val slides = mutableMapOf<Int, ByteArray>()
                val slideNotesRels = mutableMapOf<Int, ByteArray>()
                val notesSlides = mutableMapOf<String, ByteArray>()
                var presentationBytes: ByteArray? = null
                var presentationRelsBytes: ByteArray? = null
                ZipInputStream(ByteArrayInputStream(file.data)).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        val name = entry.name.replace('\\', '/')
                        if (name.startsWith("ppt/slides/slide") && name.endsWith(".xml")) {
                            val number = name.removePrefix("ppt/slides/slide").removeSuffix(".xml").toIntOrNull()
                            if (number != null) slides[number] = zip.readBytes()
                        } else if (name.startsWith("ppt/slides/_rels/slide") && name.endsWith(".xml.rels")) {
                            val number = name.removePrefix("ppt/slides/_rels/slide").removeSuffix(".xml.rels").toIntOrNull()
                            if (number != null) slideNotesRels[number] = zip.readBytes()
                        } else if (name.startsWith("ppt/notesSlides/notesSlide") && name.endsWith(".xml")) {
                            notesSlides[name] = zip.readBytes()
                        } else if (name == "ppt/presentation.xml") {
                            presentationBytes = zip.readBytes()
                        } else if (name == "ppt/_rels/presentation.xml.rels") {
                            presentationRelsBytes = zip.readBytes()
                        }
                    }
                }
                if (slides.isEmpty()) throw IllegalStateException("PPTX 缺少幻灯片")
                val notesTargets = mutableMapOf<Int, String>()
                val slideHyperlinkTargets = mutableMapOf<Int, MutableMap<String, String>>()
                for ((slideNumber, relBytes) in slideNotesRels) {
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(ByteArrayInputStream(relBytes), "UTF-8")
                    var event = parser.eventType
                    while (event != XmlPullParser.END_DOCUMENT) {
                        if (event == XmlPullParser.START_TAG && parser.name?.substringAfter(':') == "Relationship") {
                            val type = parser.getAttributeValue(null, "Type").orEmpty()
                            if (type.endsWith("/notesSlide")) {
                                var target = parser.getAttributeValue(null, "Target").orEmpty().replace('\\', '/').trimStart('/')
                                while (target.startsWith("../")) target = target.removePrefix("../")
                                if (!target.startsWith("ppt/")) target = "ppt/$target"
                                if (target in notesSlides) notesTargets[slideNumber] = target
                            } else if (type.endsWith("/hyperlink")) {
                                val id = parser.getAttributeValue(null, "Id")
                                val target = parser.getAttributeValue(null, "Target")
                                if (!id.isNullOrBlank() && !target.isNullOrBlank()) {
                                    slideHyperlinkTargets.getOrPut(slideNumber) { mutableMapOf() }[id] = target
                                }
                            }
                        }
                        event = parser.next()
                    }
                }
                val slideOrder = mutableListOf<Int>()
                if (presentationBytes != null) {
                    val slideTargets = mutableMapOf<String, Int>()
                    if (presentationRelsBytes != null) {
                        val parser = Xml.newPullParser()
                        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                        parser.setInput(ByteArrayInputStream(presentationRelsBytes), "UTF-8")
                        var event = parser.eventType
                        while (event != XmlPullParser.END_DOCUMENT) {
                            if (event == XmlPullParser.START_TAG && parser.name?.substringAfter(':') == "Relationship") {
                                val type = parser.getAttributeValue(null, "Type").orEmpty()
                                val id = parser.getAttributeValue(null, "Id")
                                val target = parser.getAttributeValue(null, "Target").orEmpty().replace('\\', '/').trimStart('/')
                                if (type.endsWith("/slide") && !id.isNullOrBlank()) {
                                    val path = if (target.startsWith("ppt/")) target else "ppt/$target"
                                    val number = path.substringAfterLast('/').removePrefix("slide").removeSuffix(".xml").toIntOrNull()
                                    if (number != null) slideTargets[id] = number
                                }
                            }
                            event = parser.next()
                        }
                    }
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(ByteArrayInputStream(presentationBytes), "UTF-8")
                    var event = parser.eventType
                    while (event != XmlPullParser.END_DOCUMENT) {
                        if (event == XmlPullParser.START_TAG && parser.name?.substringAfter(':') == "sldId") {
                            var relId: String? = null
                            for (index in 0 until parser.attributeCount) {
                                val attrName = parser.getAttributeName(index) ?: continue
                                if (attrName != "id" && (attrName.endsWith(":id") || attrName.equals("r:id", ignoreCase = true))) {
                                    relId = parser.getAttributeValue(index)
                                    break
                                }
                            }
                            relId?.let { slideTargets[it] }?.let { slideOrder.add(it) }
                        }
                        event = parser.next()
                    }
                }
                val extracted = StringBuilder()
                var slideDisplayIndex = 0
                for (number in xlsxOrderedSheetNumbers(slideOrder, slides.keys)) {
                    val data = slides[number] ?: continue
                    slideDisplayIndex += 1
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(ByteArrayInputStream(data), "UTF-8")
                    var event = parser.eventType
                    while (event != XmlPullParser.START_TAG && event != XmlPullParser.END_DOCUMENT) {
                        event = parser.next()
                    }
                    val slideHidden = parser.getAttributeValue(null, "show")?.lowercase() in setOf("0", "false", "no")
                    extracted.append("—— 幻灯片 $slideDisplayIndex${if (slideHidden) "（隐藏）" else ""} ——\n")
                    var tableDepth = 0
                    var rowCells: MutableList<String>? = null
                    var cellText: StringBuilder? = null
                    val slideHyperlinks = mutableListOf<Pair<String, String>>()
                    val slideImageDescriptions = mutableListOf<String>()
                    var pictureDepth = 0
                    var inRun = false
                    var runText: StringBuilder? = null
                    var runHyperlinkId: String? = null
                    while (event != XmlPullParser.END_DOCUMENT) {
                        if (event == XmlPullParser.START_TAG) {
                            when (parser.name.substringAfter(':')) {
                                "tbl" -> tableDepth += 1
                                "tr" -> if (tableDepth == 1) rowCells = mutableListOf()
                                "tc" -> if (tableDepth == 1) cellText = StringBuilder()
                                "pic" -> pictureDepth += 1
                                "cNvPr" -> if (pictureDepth > 0) {
                                    val description = parser.getAttributeValue(null, "descr")
                                        ?.takeIf { it.isNotBlank() }
                                        ?: parser.getAttributeValue(null, "title")?.takeIf { it.isNotBlank() }
                                    if (description != null) slideImageDescriptions.add(description)
                                }
                                "r" -> {
                                    inRun = true
                                    runText = StringBuilder()
                                    runHyperlinkId = null
                                }
                                "hlinkClick" -> if (inRun) {
                                    for (index in 0 until parser.attributeCount) {
                                        val attrName = parser.getAttributeName(index) ?: continue
                                        if (attrName == "r:id" || (attrName != "id" && attrName.endsWith(":id"))) {
                                            runHyperlinkId = parser.getAttributeValue(index)
                                            break
                                        }
                                    }
                                }
                                "t" -> {
                                    val text = parser.nextText()
                                    if (tableDepth == 1 && cellText != null) cellText?.append(text)
                                    else extracted.append(text)
                                    runText?.append(text)
                                    event = parser.eventType
                                }
                                "tab" -> if (tableDepth == 1 && cellText != null) cellText?.append('\t') else extracted.append('\t')
                                "br" -> {
                                    if (tableDepth == 1 && cellText != null) cellText?.append('\n') else extracted.append('\n')
                                    runText?.append('\n')
                                }
                            }
                        } else if (event == XmlPullParser.END_TAG) {
                            when (parser.name.substringAfter(':')) {
                                "p" -> if (tableDepth == 1 && cellText != null) {
                                    if (cellText.isNotEmpty()) cellText?.append(' ')
                                } else {
                                    extracted.append('\n')
                                }
                                "tc" -> if (tableDepth == 1) {
                                    rowCells?.add(cellText?.toString().orEmpty().trim().replace('\n', ' '))
                                    cellText = null
                                }
                                "tr" -> if (tableDepth == 1) {
                                    val line = rowCells.orEmpty().joinToString(" | ").trimEnd(' ', '|')
                                    if (line.isNotBlank()) extracted.append(line).append('\n')
                                    rowCells = null
                                }
                                "tbl" -> tableDepth = (tableDepth - 1).coerceAtLeast(0)
                                "pic" -> pictureDepth = (pictureDepth - 1).coerceAtLeast(0)
                                "r" -> {
                                    val linkText = runText?.toString().orEmpty().trim()
                                    val target = runHyperlinkId?.let { slideHyperlinkTargets[number]?.get(it) }
                                    if (linkText.isNotBlank() && !target.isNullOrBlank()) {
                                        slideHyperlinks.add(linkText to target)
                                    }
                                    inRun = false
                                    runText = null
                                    runHyperlinkId = null
                                }
                            }
                        }
                        event = parser.next()
                    }
                    extracted.append('\n')
                    if (slideHyperlinks.isNotEmpty()) {
                        extracted.append("—— 超链接 ——\n")
                        slideHyperlinks.forEach { (text, target) ->
                            extracted.append(text).append("：").append(target).append('\n')
                        }
                        extracted.append('\n')
                    }
                    if (slideImageDescriptions.isNotEmpty()) {
                        extracted.append("—— 图片说明 ——\n")
                        slideImageDescriptions.forEach { description ->
                            extracted.append(description).append('\n')
                        }
                        extracted.append('\n')
                    }
                    val notesPath = notesTargets[number]
                    if (notesPath != null) {
                        val notesParser = Xml.newPullParser()
                        notesParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                        notesParser.setInput(ByteArrayInputStream(notesSlides.getValue(notesPath)), "UTF-8")
                        var notesEvent = notesParser.eventType
                        var noteText: StringBuilder? = null
                        var noteSkip = false
                        val notesOut = StringBuilder()
                        while (notesEvent != XmlPullParser.END_DOCUMENT) {
                            if (notesEvent == XmlPullParser.START_TAG) {
                                when (notesParser.name.substringAfter(':')) {
                                    "sp" -> {
                                        noteText = StringBuilder()
                                        noteSkip = false
                                    }
                                    "ph" -> {
                                        val type = notesParser.getAttributeValue(null, "type")
                                        if (type != null && type != "body") noteSkip = true
                                    }
                                    "t" -> {
                                        val text = notesParser.nextText()
                                        if (!noteSkip) noteText?.append(text)
                                        notesEvent = notesParser.eventType
                                    }
                                    "br" -> if (!noteSkip) noteText?.append('\n')
                                }
                            } else if (notesEvent == XmlPullParser.END_TAG) {
                                when (notesParser.name.substringAfter(':')) {
                                    "p" -> if (!noteSkip && noteText?.isNotEmpty() == true) noteText?.append('\n')
                                    "sp" -> if (!noteSkip) {
                                        val text = noteText?.toString().orEmpty().trim()
                                        if (text.isNotEmpty()) {
                                            if (notesOut.isNotEmpty()) notesOut.append('\n')
                                            notesOut.append(text)
                                        }
                                        noteText = null
                                    }
                                }
                            }
                            notesEvent = notesParser.next()
                        }
                        if (notesOut.isNotEmpty()) {
                            extracted.append("—— 备注 ——\n").append(notesOut).append('\n')
                        }
                    }
                }
                loadedText = extracted.toString().trimEnd('\n')
                eof = true
                nextOffset = 1
                Log.i("DshFiles", "workspaceFiles/pptx preview ok: $path bytes=${file.data.size} slides=${slides.size} chars=${loadedText.length}")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                error = t.message ?: "读取 PowerPoint 文档失败"
                Log.w("DshFiles", "pptx preview failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            loading = false
        } else if (previewKind == FilePreviewKind.Xlsx) {
            try {
                val file = DshApiClient(connection).workspaceFilesReadBytes(scopeId, path)
                var sharedStringsBytes: ByteArray? = null
                var stylesBytes: ByteArray? = null
                var workbookBytes: ByteArray? = null
                var workbookRelsBytes: ByteArray? = null
                val sheets = mutableMapOf<Int, ByteArray>()
                val commentParts = mutableListOf<Pair<String, ByteArray>>()
                val sheetRels = mutableMapOf<Int, ByteArray>()
                val commentSheetLabels = mutableMapOf<String, String>()
                val drawingParts = mutableListOf<ByteArray>()
                ZipInputStream(ByteArrayInputStream(file.data)).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        val name = entry.name.replace('\\', '/')
                        if (name == "xl/sharedStrings.xml") {
                            sharedStringsBytes = zip.readBytes()
                        } else if (name == "xl/styles.xml") {
                            stylesBytes = zip.readBytes()
                        } else if (name == "xl/workbook.xml") {
                            workbookBytes = zip.readBytes()
                        } else if (name == "xl/_rels/workbook.xml.rels") {
                            workbookRelsBytes = zip.readBytes()
                        } else if (name.startsWith("xl/worksheets/_rels/sheet") && name.endsWith(".xml.rels")) {
                            val number = name.removePrefix("xl/worksheets/_rels/sheet").removeSuffix(".xml.rels").toIntOrNull()
                            if (number != null) sheetRels[number] = zip.readBytes()
                        } else if (name.startsWith("xl/worksheets/sheet") && name.endsWith(".xml")) {
                            val number = name.removePrefix("xl/worksheets/sheet").removeSuffix(".xml").toIntOrNull()
                            if (number != null) sheets[number] = zip.readBytes()
                        } else if (name.startsWith("xl/comments") && name.endsWith(".xml")) {
                            commentParts.add(name to zip.readBytes())
                        } else if (name.startsWith("xl/drawings/drawing") && name.endsWith(".xml")) {
                            drawingParts.add(zip.readBytes())
                        }
                    }
                }
                if (sheets.isEmpty()) throw IllegalStateException("XLSX 缺少工作表")
                val sharedStrings = mutableListOf<String>()
                if (sharedStringsBytes != null) {
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(ByteArrayInputStream(sharedStringsBytes), "UTF-8")
                    var event = parser.eventType
                    var current: StringBuilder? = null
                    var phoneticDepth = 0
                    while (event != XmlPullParser.END_DOCUMENT) {
                        val localName = parser.name?.substringAfter(':')
                        if (event == XmlPullParser.START_TAG && localName == "si") {
                            current = StringBuilder()
                            phoneticDepth = 0
                        } else if (event == XmlPullParser.START_TAG && localName == "rPh") {
                            phoneticDepth += 1
                        } else if (event == XmlPullParser.START_TAG && localName == "t") {
                            if (current != null && phoneticDepth == 0) current.append(parser.nextText())
                            event = parser.eventType
                        } else if (event == XmlPullParser.END_TAG && localName == "rPh") {
                            phoneticDepth = (phoneticDepth - 1).coerceAtLeast(0)
                        } else if (event == XmlPullParser.END_TAG && localName == "si") {
                            sharedStrings.add(current?.toString().orEmpty())
                            current = null
                        }
                        event = parser.next()
                    }
                }
                val customFormats = mutableMapOf<Int, String>()
                val xfNumFmtIds = mutableListOf<Int>()
                if (stylesBytes != null) {
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(ByteArrayInputStream(stylesBytes), "UTF-8")
                    var event = parser.eventType
                    var inCellXfs = false
                    while (event != XmlPullParser.END_DOCUMENT) {
                        val localName = parser.name?.substringAfter(':')
                        if (event == XmlPullParser.START_TAG) {
                            when (localName) {
                                "numFmt" -> {
                                    val id = parser.getAttributeValue(null, "numFmtId")?.toIntOrNull()
                                    val code = parser.getAttributeValue(null, "formatCode")
                                    if (id != null && code != null) customFormats[id] = code
                                }
                                "cellXfs" -> inCellXfs = true
                                "xf" -> if (inCellXfs) {
                                    xfNumFmtIds.add(parser.getAttributeValue(null, "numFmtId")?.toIntOrNull() ?: 0)
                                }
                            }
                        } else if (event == XmlPullParser.END_TAG && localName == "cellXfs") {
                            inCellXfs = false
                        }
                        event = parser.next()
                    }
                }
                val sheetNames = mutableMapOf<Int, String>()
                val sheetOrder = mutableListOf<Int>()
                val hiddenSheets = mutableSetOf<Int>()
                var xlsxDate1904 = false
                if (workbookBytes != null) {
                    val relTargets = mutableMapOf<String, String>()
                    if (workbookRelsBytes != null) {
                        val parser = Xml.newPullParser()
                        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                        parser.setInput(ByteArrayInputStream(workbookRelsBytes), "UTF-8")
                        var event = parser.eventType
                        while (event != XmlPullParser.END_DOCUMENT) {
                            if (event == XmlPullParser.START_TAG && parser.name?.substringAfter(':') == "Relationship") {
                                val id = parser.getAttributeValue(null, "Id")
                                val target = parser.getAttributeValue(null, "Target")
                                if (!id.isNullOrBlank() && !target.isNullOrBlank()) relTargets[id] = target
                            }
                            event = parser.next()
                        }
                    }
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(ByteArrayInputStream(workbookBytes), "UTF-8")
                    var event = parser.eventType
                    while (event != XmlPullParser.END_DOCUMENT) {
                        val workbookLocalName = parser.name?.substringAfter(':')
                        if (event == XmlPullParser.START_TAG && workbookLocalName == "workbookPr") {
                            xlsxDate1904 = parser.getAttributeValue(null, "date1904")?.lowercase() in setOf("1", "true")
                        } else if (event == XmlPullParser.START_TAG && workbookLocalName == "sheet") {
                            val name = parser.getAttributeValue(null, "name")
                            var relId: String? = null
                            for (index in 0 until parser.attributeCount) {
                                val attrName = parser.getAttributeName(index) ?: continue
                                if (attrName == "id" || attrName.endsWith(":id")) {
                                    relId = parser.getAttributeValue(index)
                                    break
                                }
                            }
                            val target = relId?.let { relTargets[it] }?.replace('\\', '/')?.trimStart('/')
                            val normalized = target?.let { if (it.startsWith("xl/")) it else "xl/$it" }
                            val number = normalized?.substringAfterLast('/')
                                ?.removePrefix("sheet")?.removeSuffix(".xml")?.toIntOrNull()
                            if (number != null && !name.isNullOrBlank()) {
                                sheetNames[number] = name
                                sheetOrder.add(number)
                                val state = parser.getAttributeValue(null, "state").orEmpty()
                                if (state.equals("hidden", ignoreCase = true) || state.equals("veryHidden", ignoreCase = true)) {
                                    hiddenSheets.add(number)
                                }
                            }
                        }
                        event = parser.next()
                    }
                }
                val extracted = StringBuilder()
                var totalRows = 0
                for (number in xlsxOrderedSheetNumbers(sheetOrder, sheets.keys)) {
                    val data = sheets[number] ?: continue
                    val sheetLabel = sheetNames[number]?.takeIf { it.isNotBlank() } ?: "sheet$number"
                    extracted.append("—— 工作表 $sheetLabel${if (number in hiddenSheets) "（隐藏）" else ""} ——\n")
                    val hyperlinkTargets = mutableMapOf<String, String>()
                    val sheetHyperlinks = mutableListOf<Triple<String, String, String>>()
                    val sheetRelBytes = sheetRels[number]
                    if (sheetRelBytes != null) {
                        try {
                            val relParser = Xml.newPullParser()
                            relParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                            relParser.setInput(ByteArrayInputStream(sheetRelBytes), "UTF-8")
                            var relEvent = relParser.eventType
                            while (relEvent != XmlPullParser.END_DOCUMENT) {
                                if (relEvent == XmlPullParser.START_TAG && relParser.name?.substringAfter(':') == "Relationship") {
                                    val type = relParser.getAttributeValue(null, "Type").orEmpty()
                                    val id = relParser.getAttributeValue(null, "Id")
                                    val target = relParser.getAttributeValue(null, "Target")
                                    if (type.endsWith("/hyperlink") && !id.isNullOrBlank() && !target.isNullOrBlank()) {
                                        hyperlinkTargets[id] = target
                                    }
                                    if (type.endsWith("/comments") && !target.isNullOrBlank()) {
                                        val raw = target.replace('\\', '/').trimStart('/')
                                        val full = if (raw.startsWith("xl/")) raw else "xl/worksheets/$raw"
                                        val parts = mutableListOf<String>()
                                        for (part in full.split('/')) {
                                            when (part) {
                                                "", "." -> {}
                                                ".." -> {
                                                    if (parts.isNotEmpty()) parts.removeAt(parts.lastIndex)
                                                }
                                                else -> parts.add(part)
                                            }
                                        }
                                        commentSheetLabels[parts.joinToString("/")] = sheetLabel
                                    }
                                }
                                relEvent = relParser.next()
                            }
                        } catch (_: Throwable) {
                            // Broken optional sheet relationships only omit link targets.
                        }
                    }
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(ByteArrayInputStream(data), "UTF-8")
                    var event = parser.eventType
                    var rowCells: MutableList<String>? = null
                    var cellType: String? = null
                    var cellValue: StringBuilder? = null
                    var cellColumn: Int? = null
                    var cellStyleIndex: Int? = null
                    var cellPhoneticDepth = 0
                    var rowCount = 0
                    var currentRowNumber = 0
                    var lastEmittedRow = 0
                    while (event != XmlPullParser.END_DOCUMENT) {
                        val localName = parser.name?.substringAfter(':')
                        if (event == XmlPullParser.START_TAG) {
                            when (localName) {
                                "row" -> {
                                    rowCells = mutableListOf()
                                    currentRowNumber = parser.getAttributeValue(null, "r")?.toIntOrNull()
                                        ?: (lastEmittedRow + 1)
                                }
                                "c" -> {
                                    cellType = parser.getAttributeValue(null, "t")
                                    cellValue = StringBuilder()
                                    cellColumn = xlsxColumnIndex(parser.getAttributeValue(null, "r"))
                                    cellStyleIndex = parser.getAttributeValue(null, "s")?.toIntOrNull()
                                    cellPhoneticDepth = 0
                                }
                                "v" -> {
                                    if (cellValue != null) cellValue.append(parser.nextText())
                                    event = parser.eventType
                                }
                                "rPh" -> if (cellValue != null) cellPhoneticDepth += 1
                                "t" -> {
                                    if (cellValue != null && cellPhoneticDepth == 0) cellValue.append(parser.nextText())
                                    event = parser.eventType
                                }
                                "hyperlink" -> {
                                    val ref = parser.getAttributeValue(null, "ref").orEmpty()
                                    var relId: String? = null
                                    for (index in 0 until parser.attributeCount) {
                                        val attrName = parser.getAttributeName(index) ?: continue
                                        if (attrName == "r:id" || (attrName != "id" && attrName.endsWith(":id"))) {
                                            relId = parser.getAttributeValue(index)
                                            break
                                        }
                                    }
                                    val target = relId?.let { hyperlinkTargets[it] }
                                        ?: parser.getAttributeValue(null, "location").orEmpty()
                                            .takeIf { it.isNotBlank() }
                                            ?.let { if (it.startsWith("#")) it else "#$it" }
                                    val display = parser.getAttributeValue(null, "display").orEmpty()
                                    if (ref.isNotBlank() && !target.isNullOrBlank()) {
                                        sheetHyperlinks.add(Triple(ref, target, display))
                                    }
                                }
                            }
                        } else if (event == XmlPullParser.END_TAG) {
                            when (localName) {
                                "rPh" -> cellPhoneticDepth = (cellPhoneticDepth - 1).coerceAtLeast(0)
                                "c" -> {
                                    val raw = cellValue?.toString().orEmpty()
                                    var display = xlsxCellDisplay(cellType, raw, sharedStrings)
                                    if (cellType == null || cellType == "n") {
                                        val serial = raw.toDoubleOrNull()
                                        if (serial != null) {
                                            val dateFormat = xlsxDateFormatCode(cellStyleIndex, xfNumFmtIds, customFormats)
                                            val date = dateFormat?.let { xlsxFormatSerialDateTime(serial, it, xlsxDate1904) }
                                            if (date != null) {
                                                display = date
                                            } else {
                                                val numberFormat = xlsxStyleFormatCode(cellStyleIndex, xfNumFmtIds, customFormats)
                                                display = xlsxFormatStyledNumber(raw, numberFormat) ?: display
                                            }
                                        }
                                    }
                                    if (cellType == "s" || cellType == "inlineStr" || cellType == "str") {
                                        val textFormat = xlsxStyleFormatCode(cellStyleIndex, xfNumFmtIds, customFormats)
                                        val formattedText = xlsxFormatTextSection(display, textFormat)
                                        if (formattedText != null) display = formattedText
                                    }
                                    if (display.isNotEmpty()) {
                                        val cells = rowCells
                                        if (cells != null) {
                                            val col = cellColumn ?: cells.size
                                            while (cells.size < col) cells.add("")
                                            if (col < cells.size) cells[col] = display else cells.add(display)
                                        }
                                    }
                                    cellType = null
                                    cellValue = null
                                    cellColumn = null
                                    cellStyleIndex = null
                                    cellPhoneticDepth = 0
                                }
                                "row" -> {
                                    xlsxSkippedRowsMarker(lastEmittedRow, currentRowNumber)?.let {
                                        extracted.append(it).append('\n')
                                    }
                                    extracted.append(rowCells.orEmpty().joinToString(" | ")).append('\n')
                                    lastEmittedRow = maxOf(lastEmittedRow, currentRowNumber)
                                    rowCells = null
                                    rowCount += 1
                                    totalRows += 1
                                    if (rowCount >= 200) break
                                }
                            }
                        }
                        if (rowCount >= 200) break
                        event = parser.next()
                    }
                    if (sheetHyperlinks.isNotEmpty()) {
                        extracted.append("—— 超链接 ——\n")
                        sheetHyperlinks.forEach { (ref, target, display) ->
                            extracted.append("$ref：$target")
                            if (display.isNotBlank()) extracted.append("（显示：$display）")
                            extracted.append('\n')
                        }
                    }
                    extracted.append('\n')
                }
                val commentLines = mutableListOf<String>()
                for ((commentPath, commentBytes) in commentParts.sortedBy { it.first.substringAfterLast('/') }) {
                    try {
                        val commentParser = Xml.newPullParser()
                        commentParser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                        commentParser.setInput(ByteArrayInputStream(commentBytes), "UTF-8")
                        var commentEvent = commentParser.eventType
                        val authors = mutableListOf<String>()
                        val entries = mutableListOf<String>()
                        var inAuthors = false
                        var authorText: StringBuilder? = null
                        var inComment = false
                        var cellRef = ""
                        var authorId = -1
                        var noteText: StringBuilder? = null
                        while (commentEvent != XmlPullParser.END_DOCUMENT) {
                            val localName = commentParser.name?.substringAfter(':')
                            if (commentEvent == XmlPullParser.TEXT && inAuthors) {
                                authorText?.append(commentParser.text)
                            } else if (commentEvent == XmlPullParser.START_TAG) {
                                when (localName) {
                                    "authors" -> inAuthors = true
                                    "author" -> if (inAuthors) authorText = StringBuilder()
                                    "comment" -> {
                                        inComment = true
                                        cellRef = commentParser.getAttributeValue(null, "ref").orEmpty()
                                        authorId = commentParser.getAttributeValue(null, "authorId")?.toIntOrNull() ?: -1
                                        noteText = StringBuilder()
                                    }
                                    "t" -> {
                                        val value = commentParser.nextText()
                                        if (inAuthors) authorText?.append(value)
                                        else if (inComment) noteText?.append(value)
                                        commentEvent = commentParser.eventType
                                    }
                                    "tab" -> if (inComment) noteText?.append('\t')
                                    "br", "cr" -> if (inComment) noteText?.append('\n')
                                }
                            } else if (commentEvent == XmlPullParser.END_TAG) {
                                when (localName) {
                                    "author" -> if (inAuthors) {
                                        authors.add(authorText?.toString().orEmpty())
                                        authorText = null
                                    }
                                    "authors" -> {
                                        inAuthors = false
                                        authorText = null
                                    }
                                    "comment" -> {
                                        val text = noteText?.toString().orEmpty().trim().replace('\n', ' ')
                                        if (text.isNotEmpty()) {
                                            val author = authors.getOrNull(authorId)?.takeIf { it.isNotBlank() } ?: "未知作者"
                                            val prefix = commentSheetLabels[commentPath]?.let { "工作表 $it / " }.orEmpty()
                                            entries.add("$prefix$cellRef（$author）：$text")
                                        }
                                        inComment = false
                                        noteText = null
                                    }
                                }
                            }
                            commentEvent = commentParser.next()
                        }
                        commentLines.addAll(entries)
                    } catch (_: Throwable) {
                        // A malformed legacy comment part must not hide cell values.
                    }
                }
                if (commentLines.isNotEmpty()) {
                    extracted.append("—— 单元格批注 ——\n")
                    commentLines.forEach { extracted.append(it).append('\n') }
                }
                val xlsxImageDescriptions = mutableListOf<String>()
                for (drawingBytes in drawingParts) {
                    try {
                        val parser = Xml.newPullParser()
                        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                        parser.setInput(ByteArrayInputStream(drawingBytes), "UTF-8")
                        var event = parser.eventType
                        var pictureDepth = 0
                        while (event != XmlPullParser.END_DOCUMENT) {
                            val localName = parser.name?.substringAfter(':')
                            if (event == XmlPullParser.START_TAG) {
                                if (localName == "pic") pictureDepth += 1
                                if (localName == "cNvPr" && pictureDepth > 0) {
                                    val description = parser.getAttributeValue(null, "descr")
                                        ?.takeIf { it.isNotBlank() }
                                        ?: parser.getAttributeValue(null, "title")?.takeIf { it.isNotBlank() }
                                    if (description != null) xlsxImageDescriptions.add(description)
                                }
                            } else if (event == XmlPullParser.END_TAG && localName == "pic") {
                                pictureDepth = (pictureDepth - 1).coerceAtLeast(0)
                            }
                            event = parser.next()
                        }
                    } catch (_: Throwable) {
                        // Broken optional drawing metadata must not hide worksheet text.
                    }
                }
                if (xlsxImageDescriptions.isNotEmpty()) {
                    val base = extracted.toString().trimEnd('\n')
                    extracted.setLength(0)
                    extracted.append(base).append("\n\n—— 图片说明 ——\n")
                    xlsxImageDescriptions.forEach { description ->
                        extracted.append(description).append('\n')
                    }
                }
                loadedText = extracted.toString().trimEnd('\n')
                eof = true
                nextOffset = 1
                Log.i("DshFiles", "workspaceFiles/xlsx preview ok: $path bytes=${file.data.size} sheets=${sheets.size} rows=$totalRows chars=${loadedText.length}")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                error = t.message ?: "读取 Excel 工作簿失败"
                Log.w("DshFiles", "xlsx preview failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            loading = false
        } else if (previewKind == FilePreviewKind.Xls) {
            try {
                val file = DshApiClient(connection).workspaceFilesReadBytes(scopeId, path)
                val previewBytes = file.data
                val probe = previewBytes.decodeToString(0, minOf(previewBytes.size, 512))
                    .removePrefix("\uFEFF").trimStart()
                val looksLikeSpreadsheetMl = previewBytes.size >= 4 &&
                    previewBytes[0] == 0xD0.toByte() && previewBytes[1] == 0xCF.toByte() &&
                    previewBytes[2] == 0x11.toByte() && previewBytes[3] == 0xE0.toByte()
                if (looksLikeSpreadsheetMl) {
                    loadedText = "此 .xls 为旧式二进制工作簿（OLE/BIFF），暂不支持文本预览。"
                } else if (!probe.startsWith("<?xml") && !probe.startsWith("<Workbook")) {
                    loadedText = "此 .xls 不是 XML Spreadsheet 2003 文本，暂不支持预览。"
                } else {
                    val parser = Xml.newPullParser()
                    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                    parser.setInput(ByteArrayInputStream(previewBytes), "UTF-8")
                    val extracted = StringBuilder()
                    var sheetOrdinal = 0
                    var tableDepth = 0
                    var rowCells: MutableList<String>? = null
                    var cellText: StringBuilder? = null
                    var rowsEmitted = 0
                    var event = parser.eventType
                    while (event != XmlPullParser.END_DOCUMENT) {
                        val localName = parser.name?.substringAfter(':')
                        if (event == XmlPullParser.START_TAG) {
                            when (localName) {
                                "Worksheet" -> {
                                    sheetOrdinal += 1
                                    val sheetName = (parser.getAttributeValue(null, "ss:Name")
                                        ?: parser.getAttributeValue(null, "Name"))?.takeIf { it.isNotBlank() }
                                    if (extracted.isNotEmpty()) extracted.append('\n')
                                    extracted.append("—— 工作表 ${sheetName ?: sheetOrdinal} ——\n")
                                    rowsEmitted = 0
                                }
                                "Table" -> tableDepth += 1
                                "Row" -> if (tableDepth == 1) {
                                    rowCells = mutableListOf()
                                    cellText = null
                                }
                                "Cell" -> if (tableDepth == 1 && rowCells != null) {
                                    val cellIndexText = parser.getAttributeValue(null, "ss:Index")
                                        ?: parser.getAttributeValue(null, "Index")
                                    val cellIndex = cellIndexText?.toIntOrNull()
                                    if (cellIndex != null) {
                                        while (rowCells.size < cellIndex - 1 && rowCells.size < 64) rowCells.add("")
                                    }
                                    cellText = StringBuilder()
                                }
                            }
                        } else if (event == XmlPullParser.TEXT) {
                            if (cellText != null) cellText?.append(parser.text ?: "")
                        } else if (event == XmlPullParser.END_TAG) {
                            when (localName) {
                                "Cell" -> if (rowCells != null) {
                                    rowCells.add(cellText?.toString().orEmpty().trim().replace('\n', ' '))
                                    cellText = null
                                }
                                "Row" -> if (rowCells != null) {
                                    val line = rowCells.joinToString(" | ").trimEnd(' ', '|')
                                    if (line.isNotBlank() && rowsEmitted < 200) {
                                        extracted.append(line).append('\n')
                                        rowsEmitted += 1
                                    }
                                    rowCells = null
                                }
                                "Table" -> {
                                    tableDepth = (tableDepth - 1).coerceAtLeast(0)
                                    rowCells = null
                                    cellText = null
                                }
                            }
                        }
                        event = parser.next()
                    }
                    loadedText = extracted.toString().trimEnd('\n')
                }
                eof = true
                nextOffset = 1
                Log.i("DshFiles", "workspaceFiles/xls preview ok: $path bytes=${file.data.size} chars=${loadedText.length}")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                error = t.message ?: "读取旧式 Excel 工作簿失败"
                Log.w("DshFiles", "xls preview failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            loading = false
        } else if (previewKind == FilePreviewKind.Odf) {
            try {
                val file = DshApiClient(connection).workspaceFilesReadBytes(scopeId, path)
                val content = ZipInputStream(ByteArrayInputStream(file.data)).use { zip ->
                    var found: ByteArray? = null
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        if (entry.name.replace('\\', '/') == "content.xml") {
                            found = zip.readBytes()
                            break
                        }
                    }
                    found
                } ?: throw IllegalStateException("ODF 缺少 content.xml")
                val parser = Xml.newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(ByteArrayInputStream(content), "UTF-8")
                val extracted = StringBuilder()
                var event = parser.eventType
                if (path.substringAfterLast('.').equals("ods", ignoreCase = true)) {
                    var sheetCount = 0
                    var currentSheetLabel = ""
                    val odsHyperlinks = mutableListOf<Triple<String, String, String>>()
                    var odsLinkHref: String? = null
                    var odsLinkText: StringBuilder? = null
                    val odsImageDescriptions = mutableListOf<String>()
                    var odsFrameDepth = 0
                    var odsFrameTitle = ""
                    var odsFrameDescription = ""
                    var odsAltKind: String? = null
                    var odsAltText: StringBuilder? = null
                    var rowCells: MutableList<String>? = null
                    var cell: StringBuilder? = null
                    var cellFallback: String? = null
                    var cellRepeat = 1
                    var cellSpan = 1
                    var rowRepeat = 1
                    var rowsEmitted = 0
                    while (event != XmlPullParser.END_DOCUMENT) {
                        val localName = parser.name?.substringAfter(':')
                        if (event == XmlPullParser.START_TAG) {
                            if (localName == "frame") {
                                odsFrameDepth += 1
                                odsFrameTitle = ""
                                odsFrameDescription = ""
                            } else if (odsFrameDepth > 0 && (localName == "title" || localName == "desc")) {
                                odsAltKind = localName
                                odsAltText = StringBuilder()
                            }
                            if (localName == "a") {
                                val href = parser.getAttributeValue(null, "xlink:href")
                                    ?: parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank()) {
                                    odsLinkHref = href
                                    odsLinkText = StringBuilder()
                                }
                            }
                            when (localName) {
                                "table" -> {
                                    sheetCount += 1
                                    rowsEmitted = 0
                                    if (extracted.isNotEmpty()) extracted.append('\n')
                                    val tableName = (parser.getAttributeValue(null, "table:name")
                                        ?: parser.getAttributeValue(null, "name"))?.takeIf { it.isNotBlank() }
                                    val tableHidden = listOf(
                                        parser.getAttributeValue(null, "table:display"),
                                        parser.getAttributeValue(null, "display"),
                                    ).any { it.equals("false", ignoreCase = true) }
                                    currentSheetLabel = tableName ?: sheetCount.toString()
                                    extracted.append("—— 工作表 $currentSheetLabel${if (tableHidden) "（隐藏）" else ""} ——\n")
                                }
                                "table-row" -> {
                                    rowCells = mutableListOf()
                                    rowRepeat = (parser.getAttributeValue(null, "number-rows-repeated")
                                        ?: parser.getAttributeValue(null, "table:number-rows-repeated"))
                                        ?.toIntOrNull()?.coerceIn(1, ODS_PREVIEW_MAX_ROWS) ?: 1
                                }
                                "table-cell", "covered-table-cell" -> {
                                    cell = StringBuilder()
                                    cellFallback = if (localName == "table-cell") {
                                        val valueType = parser.getAttributeValue(null, "office:value-type")
                                            ?: parser.getAttributeValue(null, "value-type")
                                        listOf("office:string-value", "office:value", "office:boolean-value", "office:date-value", "office:time-value")
                                            .firstNotNullOfOrNull { key ->
                                                parser.getAttributeValue(null, key)?.takeIf { v -> v.isNotBlank() }?.let { value ->
                                                    when {
                                                        key.endsWith("date-value") || key.endsWith("time-value") ->
                                                            formatOdsTemporalFallback(value)
                                                        key.endsWith("boolean-value") -> when (value.lowercase()) {
                                                            "true" -> "TRUE"
                                                            "false" -> "FALSE"
                                                            else -> value
                                                        }
                                                        (key == "value" || key.endsWith(":value")) && valueType == "percentage" ->
                                                            formatOdsPercentageFallback(value)
                                                        else -> value
                                                    }
                                                }
                                            }
                                    } else null
                                    cellRepeat = (parser.getAttributeValue(null, "number-columns-repeated")
                                        ?: parser.getAttributeValue(null, "table:number-columns-repeated"))
                                        ?.toIntOrNull()?.coerceIn(1, 64) ?: 1
                                    cellSpan = if (localName == "table-cell") {
                                        (parser.getAttributeValue(null, "number-columns-spanned")
                                            ?: parser.getAttributeValue(null, "table:number-columns-spanned"))
                                            ?.toIntOrNull()?.coerceIn(1, 64) ?: 1
                                    } else 1
                                }
                                "p", "h" -> if (cell?.isNotEmpty() == true) cell?.append(' ')
                            }
                        } else if (event == XmlPullParser.TEXT) {
                            val text = parser.text ?: ""
                            if (odsAltKind != null) {
                                odsAltText?.append(text)
                            } else {
                                cell?.append(text)
                                if (odsLinkHref != null) odsLinkText?.append(text)
                            }
                        } else if (event == XmlPullParser.END_TAG) {
                            if ((localName == "title" || localName == "desc") && odsAltText != null) {
                                val value = odsAltText.toString().trim()
                                if (localName == "title") odsFrameTitle = value else odsFrameDescription = value
                                odsAltKind = null
                                odsAltText = null
                            }
                            if (localName == "frame" && odsFrameDepth > 0) {
                                val description = odsFrameDescription.ifBlank { odsFrameTitle }
                                if (description.isNotBlank()) odsImageDescriptions.add(description)
                                odsFrameDepth = (odsFrameDepth - 1).coerceAtLeast(0)
                                odsFrameTitle = ""
                                odsFrameDescription = ""
                            }
                            when (localName) {
                                "a" -> if (odsLinkHref != null) {
                                    val linkText = odsLinkText?.toString().orEmpty().trim()
                                    if (linkText.isNotEmpty()) odsHyperlinks.add(Triple(currentSheetLabel, linkText, odsLinkHref.orEmpty()))
                                    odsLinkHref = null
                                    odsLinkText = null
                                }
                                "table-cell", "covered-table-cell" -> {
                                    val value = cell?.toString().orEmpty().trim().ifEmpty { cellFallback.orEmpty() }
                                    if (localName == "table-cell") {
                                        // A spanning cell is followed by covered-table-cell placeholders in ODS;
                                        // keep one slot here and skip those covered cells to avoid double counting.
                                        repeat(cellRepeat) {
                                            repeat(cellSpan) { index -> rowCells?.add(if (index == 0) value else "") }
                                        }
                                    }
                                    cell = null
                                    cellFallback = null
                                    cellRepeat = 1
                                    cellSpan = 1
                                }
                                "table-row" -> {
                                    val cells = rowCells
                                    if (cells != null) {
                                        val line = cells.joinToString(" | ").trimEnd(' ', '|')
                                        if (line.isNotBlank()) {
                                            val times = odsRepeatedRowCount(rowRepeat, rowsEmitted)
                                            repeat(times) { extracted.append(line).append('\n') }
                                            rowsEmitted += times
                                        }
                                    }
                                    rowCells = null
                                    rowRepeat = 1
                                }
                            }
                        }
                        event = parser.next()
                    }
                    if (odsHyperlinks.isNotEmpty()) {
                        extracted.append("\n—— 超链接 ——\n")
                        odsHyperlinks.forEach { (sheet, text, href) ->
                            extracted.append("工作表 $sheet / $text：$href\n")
                        }
                    }
                    if (odsImageDescriptions.isNotEmpty()) {
                        extracted.append("\n—— 图片说明 ——\n")
                        odsImageDescriptions.forEach { description ->
                            extracted.append(description).append('\n')
                        }
                    }
                } else {
                    var paragraphDepth = 0
                    val odfHyperlinks = mutableListOf<Pair<String, String>>()
                    var odfLinkHref: String? = null
                    var odfLinkText: StringBuilder? = null
                    val odfImageDescriptions = mutableListOf<String>()
                    var odfFrameDepth = 0
                    var odfFrameTitle = ""
                    var odfFrameDescription = ""
                    var odfAltKind: String? = null
                    var odfAltText: StringBuilder? = null
                    while (event != XmlPullParser.END_DOCUMENT) {
                        val localName = parser.name?.substringAfter(':')
                        if (event == XmlPullParser.START_TAG) {
                            if (localName == "p" || localName == "h") paragraphDepth += 1
                            if (localName == "frame") {
                                odfFrameDepth += 1
                                odfFrameTitle = ""
                                odfFrameDescription = ""
                            } else if (odfFrameDepth > 0 && (localName == "title" || localName == "desc")) {
                                odfAltKind = localName
                                odfAltText = StringBuilder()
                            }
                            if (localName == "a") {
                                val href = parser.getAttributeValue(null, "xlink:href")
                                    ?: parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank()) {
                                    odfLinkHref = href
                                    odfLinkText = StringBuilder()
                                }
                            }
                        } else if (event == XmlPullParser.TEXT) {
                            val text = parser.text ?: ""
                            if (paragraphDepth > 0) extracted.append(text)
                            if (odfLinkHref != null) odfLinkText?.append(text)
                            if (odfAltKind != null) odfAltText?.append(text)
                        } else if (event == XmlPullParser.END_TAG) {
                            if ((localName == "title" || localName == "desc") && odfAltText != null) {
                                val value = odfAltText.toString().trim()
                                if (localName == "title") odfFrameTitle = value else odfFrameDescription = value
                                odfAltKind = null
                                odfAltText = null
                            }
                            if (localName == "frame" && odfFrameDepth > 0) {
                                val description = odfFrameDescription.ifBlank { odfFrameTitle }
                                if (description.isNotBlank()) odfImageDescriptions.add(description)
                                odfFrameDepth = (odfFrameDepth - 1).coerceAtLeast(0)
                                odfFrameTitle = ""
                                odfFrameDescription = ""
                            }
                            if (localName == "a" && odfLinkHref != null) {
                                val linkText = odfLinkText?.toString().orEmpty().trim()
                                if (linkText.isNotEmpty()) odfHyperlinks.add(linkText to odfLinkHref.orEmpty())
                                odfLinkHref = null
                                odfLinkText = null
                            }
                            if (localName == "p" || localName == "h") {
                                paragraphDepth = (paragraphDepth - 1).coerceAtLeast(0)
                                extracted.append('\n')
                            }
                        }
                        event = parser.next()
                    }
                    if (odfHyperlinks.isNotEmpty()) {
                        extracted.append("\n—— 超链接 ——\n")
                        odfHyperlinks.forEach { (text, href) -> extracted.append("$text：$href\n") }
                    }
                    if (odfImageDescriptions.isNotEmpty()) {
                        extracted.append("\n—— 图片说明 ——\n")
                        odfImageDescriptions.forEach { description ->
                            extracted.append(description).append('\n')
                        }
                    }
                }
                loadedText = extracted.toString().trimEnd('\n')
                eof = true
                nextOffset = 1
                Log.i("DshFiles", "workspaceFiles/odf preview ok: $path bytes=${file.data.size} chars=${loadedText.length}")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                error = t.message ?: "读取 OpenDocument 失败"
                Log.w("DshFiles", "odf preview failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            loading = false
        } else if (previewKind == FilePreviewKind.Binary) {
            // The reference document preview shows an unsupported state for known
            // binary containers rather than a garbled text page.
            loading = false
        } else {
            try {
                val page = DshApiClient(connection).workspaceFilesRead(scopeId, path, limit = FILE_PREVIEW_PAGE_LINES)
                loadedText = page.text
                eof = page.eof
                nextOffset = page.offset + page.lines
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                error = t.message ?: "读取文件失败"
            }
            loading = false
        }
    }
    // workspaceFiles/changes for this file: reload the preview when the Host
    // reports a new version (bump watchReload, which re-keys the read effect).
    LaunchedEffect(scopeId, path, connection) {
        val conn = connection ?: return@LaunchedEffect
        val scope = scopeId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        val watcher = DshWorkspaceChangesClient(conn, scope, path)
        try {
            watcher.connect()
            Log.i("DshFilesWatch", "watch open file: $path")
            for (value in watcher.events) {
                when (value.optString("kind")) {
                    "ready" -> Log.i("DshFilesWatch", "watch ready file: $path")
                    "change" -> {
                        Log.i("DshFilesWatch", "change -> reload preview: $path")
                        watchReload += 1
                    }
                }
            }
        } catch (t: kotlinx.coroutines.CancellationException) {
            throw t
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            Log.w("DshFilesWatch", "watch failed: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            watcher.close()
        }
    }
    Column(Modifier.fillMaxSize().background(DshColors.bgBase)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(38.dp).padding(start = 6.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.height(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onBack).padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("‹ 返回文件列表", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.2.sp)
            }
            Spacer(Modifier.weight(1f))
            if (!loading && error == null && loadedText.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button) {
                            val clipboard = previewContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("dsh-file-preview", loadedText))
                            Toast.makeText(
                                previewContext,
                                if (eof) "已复制文件文本" else "已复制已加载文本（还有更多未加载）",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (eof) "复制文本" else "复制已加载",
                        color = DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
                Spacer(Modifier.width(4.dp))
            }
            Text(
                path.substringAfterLast('/'),
                color = DshColors.labelPrimary,
                fontSize = 13.sp,
                lineHeight = 18.2.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (tabs.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val active = tab == path
                    Row(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) DshColors.bgLayer2 else Color.Transparent)
                            .selectable(selected = active, role = Role.Tab) { onSelectTab(tab) }
                            .padding(start = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            tab.substringAfterLast('/').ifBlank { tab },
                            color = if (active) DshColors.labelPrimary else DshColors.labelSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            maxLines = 1,
                        )
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier.size(20.dp).clip(RoundedCornerShape(6.dp)).clickable(role = Role.Button) { onCloseTab(tab) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("×", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(DshColors.borderL3))
        when {
            loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("正在读取文件…", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
            }
            error != null -> Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "读取文件失败：${describeFilePreviewError(error.orEmpty())}",
                    color = DshColors.labelTertiary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                if (connection != null && !scopeId.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "点此重试",
                        color = DshColors.accent,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(role = Role.Button) { watchReload += 1 }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                if (tiffPageIndex > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "返回第 1 页",
                        color = DshColors.accent,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(role = Role.Button) { tiffPageIndex = 0 }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            else -> Column(
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                if (previewKind == FilePreviewKind.Image || previewKind == FilePreviewKind.Svg) {
                    if (imageBitmap != null) {
                        Image(
                            bitmap = imageBitmap!!,
                            contentDescription = "图片预览：${path.substringAfterLast('/')}" +
                                if (tiffPageCount > 1) "，第${tiffPageIndex + 1}/${tiffPageCount}页" else "",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            imageMeta ?: "",
                            color = DshColors.labelTertiary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        )
                        if (tiffPageCount > 1) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val canPrev = tiffPageIndex > 0
                                val canNext = tiffPageIndex + 1 < tiffPageCount
                                Text(
                                    "上一页",
                                    color = if (canPrev) DshColors.accent else DshColors.labelCaption,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DshColors.bgLayer2)
                                        .clickable(role = Role.Button, enabled = canPrev) { tiffPageIndex -= 1 }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                                Text(
                                    "第 ${tiffPageIndex + 1} / $tiffPageCount 页",
                                    color = DshColors.labelSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                )
                                Text(
                                    "下一页",
                                    color = if (canNext) DshColors.accent else DshColors.labelCaption,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DshColors.bgLayer2)
                                        .clickable(role = Role.Button, enabled = canNext) { tiffPageIndex += 1 }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    } else {
                        Text("无法解码图片", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
                    }
                } else if (previewKind == FilePreviewKind.Pdf) {
                    if (pdfPages.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            pdfPages.forEachIndexed { index, page ->
                                Image(
                                    bitmap = page,
                                    contentDescription = "PDF 第 ${index + 1} 页",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            imageMeta ?: "",
                            color = DshColors.labelTertiary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        )
                    } else {
                        Text("无法渲染 PDF", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
                    }
                } else if (previewKind == FilePreviewKind.Docx) {
                    Text("Word 文档 · 提取文本", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        loadedText.ifEmpty { "(空文档)" },
                        color = DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                } else if (previewKind == FilePreviewKind.Pptx) {
                    Text("PowerPoint 文档 · 提取文本", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        loadedText.ifEmpty { "(空演示文稿)" },
                        color = DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                } else if (previewKind == FilePreviewKind.Xlsx) {
                    Text("Excel 工作簿 · 提取文本（每表前 200 行）", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                    Spacer(Modifier.height(8.dp))
            Text(
                loadedText.ifEmpty { "(空工作簿)" },
                color = DshColors.labelSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        } else if (previewKind == FilePreviewKind.Xls) {
            Text("Excel 2003 XML · 提取文本（每表前 200 行）", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                loadedText.ifEmpty { "(空工作簿)" },
                color = DshColors.labelSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        } else if (previewKind == FilePreviewKind.Odf) {
                    Text("OpenDocument · 提取文本（段落）", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        loadedText.ifEmpty { "(空文档)" },
                        color = DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                } else if (previewKind == FilePreviewKind.Binary) {
                    Text(
                        "该文件为二进制格式，暂不支持预览。",
                        color = DshColors.labelTertiary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    )
                } else {
                    Text(
                        loadedText.ifEmpty { "(空文件)" },
                        color = DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    )
                    if (!eof) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DshColors.bgLayer3)
                                .clickable(role = Role.Button, enabled = !moreLoading) {
                                    moreLoading = true
                                    moreError = null
                                    scope.launch {
                                        try {
                                            val page = if (connection != null && scopeId != null) {
                                                DshApiClient(connection).workspaceFilesRead(scopeId, path, offset = nextOffset, limit = FILE_PREVIEW_PAGE_LINES)
                                            } else {
                                                throw IllegalStateException("未连接 DSH")
                                            }
                                            loadedText = if (loadedText.isEmpty()) page.text else loadedText + "\n" + page.text
                                            eof = page.eof
                                            nextOffset = page.offset + page.lines
                                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            moreError = t.message ?: "加载更多失败"
                                        }
                                        moreLoading = false
                                    }
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (moreLoading) "加载中…" else "加载更多",
                                color = DshColors.accent,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            )
                        }
                        if (moreError != null) {
                            Spacer(Modifier.height(4.dp))
                            Text("加载更多失败：$moreError", color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceFileIcon(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = DshColors.labelSecondary, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun WorkspaceEntryRow(entry: DshWorkspaceEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(29.5.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (entry.type == "directory") Icons.Outlined.Folder else Icons.Outlined.Description,
            contentDescription = null,
            tint = DshColors.labelSecondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            entry.name,
            color = DshColors.labelPrimary,
            fontSize = 13.sp,
            lineHeight = 19.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Maps the next key pressed in sticky Ctrl mode to its ASCII control code. */
internal fun terminalCtrlCharacter(key: Char): Char? {
    val upper = key.uppercaseChar()
    if (upper in 'A'..'Z') return (upper.code - 'A'.code + 1).toChar()
    return when (key) {
        ' ', '@' -> '\u0000'
        '[' -> '\u001b'
        '\\' -> '\u001c'
        ']' -> '\u001d'
        '^' -> '\u001e'
        '_' -> '\u001f'
        '?' -> '\u007f'
        else -> null
    }
}

internal fun terminalCtrlKeyName(key: Char): String {
    val upper = key.uppercaseChar()
    if (upper in 'A'..'Z') return "Ctrl+$upper"
    return when (key) {
        ' ' -> "Ctrl+Space"
        '@' -> "Ctrl+@"
        '[' -> "Ctrl+["
        '\\' -> "Ctrl+\\"
        ']' -> "Ctrl+]"
        '^' -> "Ctrl+^"
        '_' -> "Ctrl+_"
        '?' -> "Ctrl+?"
        else -> "Ctrl+$key"
    }
}

/** xterm-style sequences sent by the horizontal software-keyboard bar. */
internal val terminalKeySequences: List<Pair<String, String>> = listOf(
    "Esc" to "\u001b",
    "Tab" to "\t",
    "Ctrl+C" to "\u0003",
    "Ctrl+A" to "\u0001",
    "Ctrl+E" to "\u0005",
    "Ctrl+U" to "\u0015",
    "Ctrl+W" to "\u0017",
    "Ctrl+B" to "\u0002",
    "Ctrl+F" to "\u0006",
    "Ctrl+H" to "\u0008",
    "Ctrl+J" to "\u000a",
    "Ctrl+K" to "\u000b",
    "Ctrl+N" to "\u000e",
    "Ctrl+P" to "\u0010",
    "Ctrl+Y" to "\u0019",
    "Ctrl+D" to "\u0004",
    "Ctrl+Z" to "\u001a",
    "Ctrl+L" to "\u000c",
    "Ctrl+R" to "\u0012",
    "Ctrl+Space" to "\u0000",
    "←" to "\u001b[D",
    "↑" to "\u001b[A",
    "↓" to "\u001b[B",
    "→" to "\u001b[C",
    "Home" to "\u001b[H",
    "End" to "\u001b[F",
    "PgUp" to "\u001b[5~",
    "PgDn" to "\u001b[6~",
    "Ins" to "\u001b[2~",
    "Del" to "\u001b[3~",
    "Shift+Tab" to "\u001b[Z",
    "Ctrl+←" to "\u001b[1;5D",
    "Ctrl+↑" to "\u001b[1;5A",
    "Ctrl+↓" to "\u001b[1;5B",
    "Ctrl+→" to "\u001b[1;5C",
    "F1" to "\u001bOP",
    "F2" to "\u001bOQ",
    "F3" to "\u001bOR",
    "F4" to "\u001bOS",
    "F5" to "\u001b[15~",
    "F6" to "\u001b[17~",
    "F7" to "\u001b[18~",
    "F8" to "\u001b[19~",
    "F9" to "\u001b[20~",
    "F10" to "\u001b[21~",
    "F11" to "\u001b[23~",
    "F12" to "\u001b[24~",
)

internal fun terminalKeySequence(label: String): String? =
    terminalKeySequences.firstOrNull { it.first == label }?.second

@Composable
private fun TerminalPanel(
    state: ChatUiState,
    connection: DshConnection?,
    initialTerminalId: String? = null,
    onCloseTab: () -> Unit,
    onCloseSidebar: () -> Unit,
    onNewTab: () -> Unit,
) {
    val scopeId = state.selectedSessionId
    var title by remember { mutableStateOf("终端") }
    var terminalCols by remember { mutableStateOf(0) }
    var displayText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("正在准备终端…") }
    var command by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchCaseSensitive by remember { mutableStateOf(false) }
    var searchUseRegex by remember { mutableStateOf(false) }
    var searchMatchIndex by remember { mutableStateOf(0) }
    var terminalViewportPx by remember { mutableStateOf(0) }
    var ctrlArmed by remember { mutableStateOf(false) }
    var terminalClient by remember { mutableStateOf<DshTerminalClient?>(null) }
    var attachEpoch by remember { mutableStateOf(0) }
    var terminalActivity by remember { mutableStateOf(0) }
    var sendToken by remember { mutableStateOf(0) }
    var terminalId by remember(initialTerminalId) { mutableStateOf<String?>(initialTerminalId) }
    val terminalFontSize = DshThemePreference.terminalFontSize.coerceIn(8, 24)
    val terminalActionScope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    LaunchedEffect(ctrlArmed) {
        if (ctrlArmed) {
            delay(5000)
            if (ctrlArmed) {
                ctrlArmed = false
                Log.i("DshTerminal", "ctrl modifier timeout armed=false")
            }
        }
    }
    LaunchedEffect(scopeId, connection, attachEpoch) {
        val conn = connection
        if (conn == null || scopeId.isNullOrBlank()) {
            statusText = "未连接 DSH"
            return@LaunchedEffect
        }
        statusText = "正在准备终端…"
        if (terminalId == null) {
            val info: DshTerminalInfo = try {
                DshApiClient(conn).terminalCreate(scopeId, UUID.randomUUID().toString())
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                statusText = "打开终端失败：${t.message}"
                return@LaunchedEffect
            }
            terminalId = info.id
            title = info.title.ifBlank { "终端" }
            if (info.cols > 0) terminalCols = info.cols
        }
        val term = DshTerminalClient(conn, scopeId, terminalId!!)
        terminalClient = term
        term.connect()
        val raw = StringBuilder()
        statusText = "已连接"
        try {
            for (value in term.frames) {
                when (value.optString("type")) {
                    "snapshot" -> raw.setLength(0).also { raw.append(value.optString("screen")) }
                    "output" -> raw.append(value.optString("data"))
                    "state" -> {
                        val infoObj = value.optJSONObject("info")
                        val t = infoObj?.optString("title").orEmpty()
                        if (t.isNotBlank()) title = t
                        val cols = infoObj?.optInt("cols") ?: 0
                        if (cols > 0) terminalCols = cols
                    }
                }
                displayText = terminalPlainText(raw.toString(), terminalCols)
                terminalActivity += 1
            }
        } finally {
            term.close()
            terminalClient = null
        }
        if (displayText.isEmpty()) statusText = "终端已关闭"
    }
    LaunchedEffect(displayText, searchOpen, searchQuery) {
        if (displayText.isNotEmpty() && (!searchOpen || searchQuery.isEmpty())) {
            snapshotFlow { scroll.maxValue }.collectLatest { max ->
                if (max > 0) scroll.animateScrollTo(max)
            }
        }
    }
    val closeTerminalTab: () -> Unit = closeTab@{
        val id = terminalId
        val conn = connection
        if (id == null || conn == null || scopeId.isNullOrBlank()) {
            onCloseTab()
            return@closeTab
        }
        terminalActionScope.launch {
            try {
                DshApiClient(conn).terminalClose(scopeId, id)
                Log.i("DshTerminal", "terminal/close ok: $id")
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshTerminal", "terminal/close failed: ${t.javaClass.simpleName}: ${t.message}")
            }
            onCloseTab()
        }
    }
    fun sendTerminalCommand() {
        val toSend = command
        if (toSend.isEmpty() || terminalClient == null) return
        command = ""
        ctrlArmed = false
        val wrote = terminalClient?.writeText(toSend + "\r") == true
        Log.i("DshTerminal", "write command chars=${toSend.length}")
        if (wrote) {
            // Re-fetch a fresh attach snapshot once output goes quiet (not a
            // fixed delay); this makes the latest prompt/output visible even
            // when live incremental text scrolling is stale.
            sendToken += 1
            val token = sendToken
            terminalActionScope.launch {
                var lastActivity = terminalActivity
                var quietMs = 0
                var elapsed = 0
                while (elapsed < 8000 && sendToken == token) {
                    delay(150)
                    elapsed += 150
                    val activity = terminalActivity
                    if (activity != lastActivity) {
                        lastActivity = activity
                        quietMs = 0
                    } else {
                        quietMs += 150
                    }
                    if (elapsed >= 300 && quietMs >= 600) break
                }
                if (sendToken == token) {
                    Log.i("DshTerminal", "idle snapshot refresh token=$token after ${elapsed}ms")
                    attachEpoch += 1
                }
            }
        }
    }
    val searchCalculation = remember(displayText, searchQuery, searchCaseSensitive, searchUseRegex) {
        if (searchQuery.isEmpty()) {
            null
        } else {
            runCatching {
                val pattern = if (searchUseRegex) searchQuery else Regex.escape(searchQuery)
                val options = if (searchCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
                Regex(pattern, options).findAll(displayText).map { it.range }.toList()
            }
        }
    }
    val searchRanges = searchCalculation?.getOrNull().orEmpty()
    val searchInvalid = searchCalculation?.isFailure == true
    val currentSearchIndex = if (searchRanges.isEmpty()) 0 else searchMatchIndex.coerceIn(0, searchRanges.lastIndex)
    LaunchedEffect(searchQuery, searchCaseSensitive, searchUseRegex) { searchMatchIndex = 0 }
    val density = LocalDensity.current
    val terminalLineHeightPx = with(density) { (terminalFontSize * 1.423f).sp.toPx() }
    val terminalTopPaddingPx = with(density) { 12.dp.toPx() }
    LaunchedEffect(searchRanges, currentSearchIndex, searchOpen, terminalViewportPx) {
        if (searchOpen && searchRanges.isNotEmpty()) {
            delay(32)
            val range = searchRanges[currentSearchIndex]
            val line = displayText.take(range.first).count { it == '\n' }
            val target = (terminalTopPaddingPx + line * terminalLineHeightPx - terminalViewportPx / 2f + terminalLineHeightPx / 2f)
                .coerceAtLeast(0f)
                .toInt()
            scroll.animateScrollTo(target.coerceAtMost(scroll.maxValue))
        }
    }
    Column(Modifier.fillMaxSize().background(DshColors.bgBase)) {
        Box(Modifier.fillMaxWidth().height(38.dp)) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .width(110.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DshColors.bgLayer2)
                        .padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(DshIcons.terminalOutlineRegular, contentDescription = null, tint = DshColors.labelPrimary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        title,
                        color = DshColors.labelPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.2.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Box(Modifier.size(14.dp).clickable(role = Role.Button, onClick = closeTerminalTab), contentAlignment = Alignment.Center) {
                        Icon(
                            DshIcons.plusOutlineMedium,
                            contentDescription = "关闭终端标签",
                            tint = DshColors.labelSecondary,
                            modifier = Modifier.size(10.dp).graphicsLayer { rotationZ = 45f },
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onNewTab), contentAlignment = Alignment.Center) {
                    Icon(DshIcons.plusOutlineMedium, contentDescription = "新建标签页", tint = DshColors.labelSecondary, modifier = Modifier.size(16.dp))
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button) {
                            searchOpen = !searchOpen
                            if (!searchOpen) {
                                searchQuery = ""
                                searchMatchIndex = 0
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        DshIcons.searchOutlineRegular,
                        contentDescription = if (searchOpen) "关闭终端搜索" else "搜索终端",
                        tint = if (searchOpen) DshColors.accent else DshColors.labelSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RightTopButton(Icons.Outlined.CloseFullscreen, "退出全屏") { onCloseSidebar() }
                Spacer(Modifier.width(4.dp))
                RightTopButton(DshIcons.panelLeftOutlineRegular, "收起右侧边栏") { onCloseSidebar() }
            }
        }
        if (searchOpen) {
            Row(
                modifier = Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DshIcons.searchOutlineRegular, contentDescription = null, tint = DshColors.labelSecondary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text("搜索终端输出…", color = DshColors.labelCaption, fontSize = 13.sp, lineHeight = 19.5.sp)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 19.5.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clickable(role = Role.Button) { searchCaseSensitive = !searchCaseSensitive }
                        .semantics { contentDescription = if (searchCaseSensitive) "区分大小写：开" else "区分大小写：关" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Aa",
                        color = if (searchCaseSensitive) DshColors.accent else DshColors.labelSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clickable(role = Role.Button) { searchUseRegex = !searchUseRegex }
                        .semantics { contentDescription = if (searchUseRegex) "正则表达式：开" else "正则表达式：关" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        ".*",
                        color = if (searchUseRegex) DshColors.accent else DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Text(
                        when {
                            searchInvalid -> "表达式无效"
                            searchRanges.isEmpty() -> "无匹配"
                            else -> "${currentSearchIndex + 1}/${searchRanges.size}"
                        },
                        color = if (searchInvalid || searchRanges.isEmpty()) DshColors.labelTertiary else DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    if (searchRanges.isNotEmpty()) {
                        Spacer(Modifier.width(2.dp))
                        Box(
                            modifier = Modifier.size(24.dp).clickable(role = Role.Button) {
                                searchMatchIndex = (currentSearchIndex - 1 + searchRanges.size) % searchRanges.size
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                DshIcons.chevronDownOutlineRegular,
                                contentDescription = "上一处匹配",
                                tint = DshColors.labelSecondary,
                                modifier = Modifier.size(14.dp).graphicsLayer { rotationZ = 180f },
                            )
                        }
                        Box(
                            modifier = Modifier.size(24.dp).clickable(role = Role.Button) {
                                searchMatchIndex = (currentSearchIndex + 1) % searchRanges.size
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                DshIcons.chevronDownOutlineRegular,
                                contentDescription = "下一处匹配",
                                tint = DshColors.labelSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(2.dp))
                    Box(
                        modifier = Modifier.size(20.dp).clickable(role = Role.Button) {
                            searchQuery = ""
                            searchMatchIndex = 0
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            DshIcons.plusOutlineMedium,
                            contentDescription = "清空终端搜索",
                            tint = DshColors.labelSecondary,
                            modifier = Modifier.size(10.dp).graphicsLayer { rotationZ = 45f },
                        )
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(DshColors.borderL3))
        }
        Box(Modifier.fillMaxWidth().weight(1f).onSizeChanged { terminalViewportPx = it.height }) {
            if (displayText.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(statusText, color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    val highlightedTerminal = if (searchQuery.isEmpty() || searchInvalid || searchRanges.isEmpty()) {
                        AnnotatedString(displayText)
                    } else {
                        buildAnnotatedString {
                            var last = 0
                            for ((matchIndex, range) in searchRanges.withIndex()) {
                                if (range.first > last) append(displayText.substring(last, range.first))
                                withStyle(SpanStyle(background = DshColors.accent.copy(alpha = if (matchIndex == currentSearchIndex) 0.68f else 0.32f))) {
                                    append(displayText.substring(range.first, range.last + 1))
                                }
                                last = range.last + 1
                            }
                            if (last < displayText.length) append(displayText.substring(last))
                        }
                    }
                    Text(
                        highlightedTerminal,
                        color = DshColors.labelPrimary,
                        fontSize = terminalFontSize.sp,
                        lineHeight = (terminalFontSize * 1.423f).sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    )
                }
            }
        }
        // xterm-style control keys for the software keyboard (Esc/Tab/Ctrl+C/arrows).
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TerminalKeyButton(if (ctrlArmed) "Ctrl•" else "Ctrl", enabled = terminalClient != null) {
                ctrlArmed = !ctrlArmed
                Log.i("DshTerminal", "ctrl modifier armed=$ctrlArmed")
            }
            Spacer(Modifier.width(6.dp))
            terminalKeySequences.forEach { (label, seq) ->
                TerminalKeyButton(label, enabled = terminalClient != null) {
                    if (terminalClient?.writeText(seq) == true) {
                        Log.i("DshTerminal", "key $label sent seq=${seq.length} chars")
                    }
                }
                Spacer(Modifier.width(6.dp))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(50.dp).padding(start = 10.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL2, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (command.isEmpty()) {
                    Text("输入命令…", color = DshColors.labelCaption, fontSize = 13.sp, lineHeight = 19.5.sp)
                }
                BasicTextField(
                    value = command,
                    onValueChange = { newValue ->
                        val addition = if (newValue.startsWith(command)) newValue.substring(command.length) else ""
                        if (ctrlArmed && addition.isNotEmpty()) {
                            val key = addition.trim().firstOrNull() ?: addition.first()
                            val control = terminalCtrlCharacter(key)
                            if (control != null) {
                                if (terminalClient?.writeText(control.toString()) == true) {
                                    Log.i("DshTerminal", "ctrl modifier key ${terminalCtrlKeyName(key)} sent seq=1 chars")
                                }
                                ctrlArmed = false
                            } else {
                                command = newValue
                            }
                        } else {
                            command = newValue
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendTerminalCommand() }),
                    textStyle = TextStyle(
                        color = DshColors.labelPrimary,
                        fontSize = terminalFontSize.sp,
                        lineHeight = (terminalFontSize * 1.5f).sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    ),
                    cursorBrush = SolidColor(DshColors.accent),
                    modifier = Modifier.fillMaxWidth().onFocusChanged { focusState ->
                        if (!focusState.isFocused && ctrlArmed) {
                            ctrlArmed = false
                            Log.i("DshTerminal", "ctrl modifier lost focus armed=false")
                        }
                    },
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .width(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (terminalClient != null && command.isNotEmpty()) DshColors.accent else DshColors.bgLayer3)
                    .clickable(role = Role.Button, enabled = terminalClient != null && command.isNotEmpty(), onClick = { sendTerminalCommand() }),
                contentAlignment = Alignment.Center,
            ) {
                Text("发送", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun TerminalKeyButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(DshColors.bgLayer2)
            .clickable(role = Role.Button, enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (enabled) DshColors.labelPrimary else DshColors.labelTertiary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun RightTopButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = DshColors.labelSecondary, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun RightToolCard(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    tint: Color,
    height: androidx.compose.ui.unit.Dp,
    trailingChevron: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(RightCardBackground)
            .border(1.dp, RightCardBorder, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 19.6.sp)
                if (trailingChevron) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        DshIcons.chevronDownOutlineRegular,
                        contentDescription = "选择 Shell",
                        tint = DshColors.labelTertiary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 15.4.sp)
            }
        }
    }
}
