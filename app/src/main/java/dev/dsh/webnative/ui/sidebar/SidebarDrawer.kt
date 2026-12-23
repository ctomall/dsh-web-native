package dev.dsh.webnative.ui.sidebar

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.dsh.webnative.ui.icons.DshBrand
import dev.dsh.webnative.ui.icons.DshIcons
import dev.dsh.webnative.ui.theme.DshColors
import dev.dsh.webnative.data.DshApiClient
import dev.dsh.webnative.data.DshConnection
import dev.dsh.webnative.data.DshSessionSearchHit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SidebarBackground: Color get() = DshColors.sidebarBackground
private val NewSessionFill: Color get() = DshColors.newSessionFill

private val SIDEBAR_WORKSPACES = listOf(
    "erp",
    "llama · /home/llama/erp",
    "llama · /home/llama/cesi",
    "hermes · /home/pro/123",
    "llama · /home/llama/odoo-deploy",
    "ai-ctomall",
    "Ctomall",
    "默认工作区",
)

data class SidebarSessionItem(val id: String, val title: String, val running: Boolean = false, val cwd: String? = null)

internal fun sameSidebarWorkspacePath(a: String?, b: String?): Boolean {
    fun normalized(value: String?): String =
        value.orEmpty().trim().replace('\\', '/').trimEnd('/').lowercase(java.util.Locale.ROOT)
    val left = normalized(a)
    val right = normalized(b)
    return left.isNotEmpty() && right.isNotEmpty() && left == right
}

internal fun sidebarSessionsForWorkspace(
    sessions: List<SidebarSessionItem>,
    workspacePath: String?,
): List<SidebarSessionItem> =
    if (workspacePath.isNullOrBlank()) emptyList()
    else sessions.filter { sameSidebarWorkspacePath(it.cwd, workspacePath) }

/**
 * Sidebar order: pinned sessions first in the Host's pinnedSessionIds order
 * (newest pin first), then the remaining live sessions in session/list order.
 * Archived sessions are excluded here and rendered in their own section.
 */
fun orderSidebarSessions(
    sessions: List<SidebarSessionItem>,
    pinnedSessionIds: List<String>,
    archivedSessionIds: List<String>,
): List<SidebarSessionItem> {
    val archived = archivedSessionIds.toSet()
    val live = sessions.filter { it.id !in archived }
    val pinnedSet = pinnedSessionIds.toSet()
    val pinned = pinnedSessionIds.mapNotNull { id -> live.firstOrNull { it.id == id } }
    return pinned + live.filter { it.id !in pinnedSet }
}

fun archivedSidebarSessions(
    sessions: List<SidebarSessionItem>,
    archivedSessionIds: List<String>,
): List<SidebarSessionItem> {
    val archived = archivedSessionIds.toSet()
    return sessions.filter { it.id in archived }
}

private val SIDEBAR_SESSIONS = listOf(
    SidebarSessionItem("sample-0", "用安卓原生复刻 dsh 手机端"),
    SidebarSessionItem("sample-1", "WhatsApp伴侣正式版开发与在线升级"),
    SidebarSessionItem("sample-2", "聊城市竖屏唯美宣传片"),
    SidebarSessionItem("sample-3", "图片剪辑30秒竖屏英文视频，增加高级运镜"),
    SidebarSessionItem("sample-4", "湿巾工厂竖屏英文宣传片"),
)

/**
 * The DSH web mobile sidebar drawer, measured at 390×844: 280px wide,
 * #1B1B1C fill over a 50% black mask, rows/labels reproduced from the live
 * DOM (`docs/reference/measurements/sidebar-metrics.json`).
 */
@Composable
fun SidebarDrawer(
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
    onNewChat: () -> Unit = {},
    sessions: List<SidebarSessionItem>? = null,
    selectedSessionId: String? = null,
    onSessionClick: (String) -> Unit = {},
    onMoreClick: () -> Unit = {},
    onAutomationClick: () -> Unit = {},
    onPluginsClick: () -> Unit = {},
    connection: DshConnection? = null,
    onRenameSession: suspend (String, String) -> String = { _, title -> title },
    pinnedSessionIds: List<String> = emptyList(),
    archivedSessionIds: List<String> = emptyList(),
    onSetPinned: (String, Boolean) -> Unit = { _, _ -> },
    onSetArchived: (String, Boolean) -> Unit = { _, _ -> },
    workspaces: List<String>? = null,
    defaultWorkspaceTitle: String? = null,
    onRenameWorkspace: suspend (String, String) -> String = { _, title -> title },
    onDeleteWorkspace: suspend (String) -> Unit = {},
    onWorkspaceNewChat: (String) -> Unit = {},
    onMoveWorkspace: suspend (String, String?) -> Unit = { _, _ -> },
    onAddWorkspace: suspend (String) -> String = { _ -> "" },
    workspacePaths: Map<String, String> = emptyMap(),
    onWorkspaceSelected: (String) -> Unit = {},
) {
    val swallowInteraction = remember { MutableInteractionSource() }
    val sessionRows = sessions ?: SIDEBAR_SESSIONS
    val workspaceRows = workspaces?.takeIf { it.isNotEmpty() } ?: SIDEBAR_WORKSPACES
    val defaultWorkspace = defaultWorkspaceTitle ?: workspaceRows.lastOrNull()
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var searchHits by remember { mutableStateOf<List<DshSessionSearchHit>>(emptyList()) }
    var searchLoading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var renameTarget by remember { mutableStateOf<SidebarSessionItem?>(null) }
    var renameText by remember { mutableStateOf("") }
    var renameError by remember { mutableStateOf<String?>(null) }
    var renameBusy by remember { mutableStateOf(false) }
    var menuTarget by remember { mutableStateOf<SidebarSessionItem?>(null) }
    var archiveTarget by remember { mutableStateOf<SidebarSessionItem?>(null) }
    var showArchived by remember { mutableStateOf(false) }
    var workspaceMenuTarget by remember { mutableStateOf<String?>(null) }
    var workspaceRenameTarget by remember { mutableStateOf<String?>(null) }
    var workspaceRenameText by remember { mutableStateOf("") }
    var workspaceRenameError by remember { mutableStateOf<String?>(null) }
    var workspaceDeleteTarget by remember { mutableStateOf<String?>(null) }
    var workspaceDeleteError by remember { mutableStateOf<String?>(null) }
    var workspaceMoveError by remember { mutableStateOf<String?>(null) }
    var workspaceBusy by remember { mutableStateOf(false) }
    var addWorkspaceOpen by remember { mutableStateOf(false) }
    var addWorkspacePath by remember { mutableStateOf("") }
    var addWorkspaceError by remember { mutableStateOf<String?>(null) }
    var addWorkspaceBusy by remember { mutableStateOf(false) }
    var workspaceFilter by remember { mutableStateOf<String?>(null) }
    val renameScope = rememberCoroutineScope()
    LaunchedEffect(searchOpen, query, connection) {
        val q = query.trim()
        if (!searchOpen || q.isEmpty()) {
            searchHits = emptyList()
            searchLoading = false
            searchError = null
            return@LaunchedEffect
        }
        delay(250)
        if (connection == null) {
            searchHits = emptyList()
            searchError = "未连接"
            searchLoading = false
            return@LaunchedEffect
        }
        searchLoading = true
        searchError = null
        try {
            searchHits = DshApiClient(connection).sessionSearch(q).hits
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            searchHits = emptyList()
            searchError = t.message ?: "搜索失败"
        }
        searchLoading = false
    }
    LaunchedEffect(workspaceRows) {
        if (workspaceFilter != null && workspaceFilter !in workspaceRows) workspaceFilter = null
    }
    val workspaceScopedRows = workspaceFilter?.let { name ->
        sidebarSessionsForWorkspace(sessionRows, workspacePaths[name])
    } ?: sessionRows
    val hitBySession = searchHits.associateBy { it.sessionId }
    val liveSessions = if (sessions == null) workspaceScopedRows else orderSidebarSessions(workspaceScopedRows, pinnedSessionIds, archivedSessionIds)
    val archivedSessions = if (sessions == null) emptyList() else archivedSidebarSessions(workspaceScopedRows, archivedSessionIds)
    val shownSessions = if (query.isBlank()) liveSessions else {
        val local = liveSessions.filter { it.title.contains(query, ignoreCase = true) }
        val content = liveSessions.filter { hitBySession.containsKey(it.id) }
        (local + content).distinctBy { it.id }
    }
    val activeSessionId = selectedSessionId ?: if (sessions == null) sessionRows.firstOrNull()?.id else null
    Column(
        modifier = modifier
            .width(280.dp)
            .fillMaxHeight()
            .background(SidebarBackground)
            .clickable(interactionSource = swallowInteraction, indication = null) {}
            .padding(horizontal = 8.dp)
            .padding(top = 6.dp, bottom = 6.dp),
    ) {
        Spacer(Modifier.height(18.dp))
        BrandHeader(onClose = onClose, onNewChat = onNewChat)
        Spacer(Modifier.height(18.dp))
        NewChatButton(onClick = onNewChat)
        Spacer(Modifier.height(18.dp))
        NavSection(
            onAutomationClick = onAutomationClick,
            onPluginsClick = onPluginsClick,
            onMoreClick = onMoreClick,
        )
        Spacer(Modifier.height(10.dp))
        WorkspaceHeader(
            searchOpen = searchOpen,
            showArchived = showArchived,
            query = query,
            onSearchClick = {
                searchOpen = !searchOpen
                if (!searchOpen) query = ""
            },
            onQueryChange = { query = it },
            onAddWorkspaceClick = {
                addWorkspaceError = null
                addWorkspaceOpen = true
            },
            onViewOptionsClick = { showArchived = !showArchived },
        )
        if (workspaceFilter != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "工作区筛选：$workspaceFilter",
                    color = DshColors.labelTertiary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "清除",
                    color = DshColors.accent,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(role = Role.Button) { workspaceFilter = null }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
        if (searchOpen && query.isNotBlank() && (searchLoading || searchError != null)) {
            Text(
                text = if (searchLoading) "正在搜索会话内容…" else "内容搜索不可用，仅按标题筛选",
                color = DshColors.labelTertiary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 2.dp),
            )
        }
        if (searchOpen && query.isNotBlank() && !searchLoading && shownSessions.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "没有匹配的会话",
                    color = DshColors.labelTertiary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "清除搜索",
                    color = DshColors.accent,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(role = Role.Button) { query = "" }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
        WorkspaceAndSessions(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            sessions = shownSessions,
            archivedSessions = if (query.isBlank()) archivedSessions else emptyList(),
            showArchived = showArchived,
            onToggleArchived = { showArchived = !showArchived },
            pinnedSessionIds = pinnedSessionIds,
            selectedSessionId = activeSessionId,
            onSessionClick = onSessionClick,
            snippets = hitBySession.mapValues { it.value.snippet },
            onOpenMenu = { item -> menuTarget = item },
            workspaces = workspaceRows,
            defaultWorkspace = defaultWorkspace,
            onWorkspaceMenu = { name -> workspaceMenuTarget = name; workspaceMoveError = null },
            onWorkspaceNewChat = onWorkspaceNewChat,
            activeWorkspace = workspaceFilter,
            workspaceFilteredEmpty = workspaceFilter != null && workspaceScopedRows.isEmpty() && query.isBlank(),
            onWorkspaceClick = { name ->
                val next = if (workspaceFilter == name) null else name
                workspaceFilter = next
                if (next != null) onWorkspaceSelected(name)
            },
        )
        BottomMoreRow(onClick = onMoreClick)
        Spacer(Modifier.height(4.dp))
    }
    val target = renameTarget
    if (target != null) {
        Dialog(onDismissRequest = { if (!renameBusy) renameTarget = null }) {
            Column(
                modifier = Modifier
                    .width(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DshColors.bgLayer1)
                    .border(0.5.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text("重命名会话", color = DshColors.labelPrimary, fontSize = 15.sp, lineHeight = 21.sp)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DshColors.bgLayer2)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = renameText,
                        onValueChange = { renameText = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (renameError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("重命名失败：$renameError", color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, enabled = !renameBusy) { renameTarget = null }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!renameBusy && renameText.isNotBlank()) DshColors.accent else DshColors.bgLayer3)
                            .clickable(role = Role.Button, enabled = !renameBusy && renameText.isNotBlank()) {
                                renameBusy = true
                                renameError = null
                                renameScope.launch {
                                    try {
                                        onRenameSession(target.id, renameText.trim())
                                        renameTarget = null
                                    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                        renameError = t.message ?: "重命名失败"
                                    }
                                    renameBusy = false
                                }
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("保存", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
    val menuItem = menuTarget
    if (menuItem != null) {
        val pinned = menuItem.id in pinnedSessionIds
        val archived = menuItem.id in archivedSessionIds
        Dialog(onDismissRequest = { menuTarget = null }) {
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DshColors.bgLayer1)
                    .border(0.5.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                    .padding(8.dp),
            ) {
                Text(
                    text = menuItem.title,
                    color = DshColors.labelTertiary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
                if (!archived) {
                    SessionMenuRow(if (pinned) "取消置顶" else "置顶会话") {
                        menuTarget = null
                        onSetPinned(menuItem.id, !pinned)
                    }
                }
                SessionMenuRow("重命名") {
                    menuTarget = null
                    renameTarget = menuItem
                    renameText = menuItem.title
                    renameError = null
                }
                if (archived) {
                    SessionMenuRow("取消归档") {
                        menuTarget = null
                        onSetArchived(menuItem.id, false)
                    }
                } else {
                    SessionMenuRow("归档会话") {
                        menuTarget = null
                        archiveTarget = menuItem
                    }
                }
            }
        }
    }
    val archiving = archiveTarget
    if (archiving != null) {
        Dialog(onDismissRequest = { archiveTarget = null }) {
            Column(
                modifier = Modifier
                    .width(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DshColors.bgLayer1)
                    .border(0.5.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text(
                    if (archiving.running) "停止并归档此会话？" else "归档此会话？",
                    color = DshColors.labelPrimary,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (archiving.running)
                        "“${archiving.title}”仍有正在进行的工作。归档会先停止这些工作；之后可在侧栏「已归档」中恢复会话，被停止的工作不会自动继续。"
                    else
                        "“${archiving.title}”将从会话列表收起；之后可在侧栏「已归档」中恢复会话。",
                    color = DshColors.labelSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) { archiveTarget = null }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp) }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DshColors.error)
                            .clickable(role = Role.Button) {
                                val target = archiving
                                archiveTarget = null
                                onSetArchived(target.id, true)
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(if (archiving.running) "停止并归档" else "归档", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp) }
                }
            }
        }
    }
    val wsMenu = workspaceMenuTarget
    if (wsMenu != null) {
        Dialog(onDismissRequest = { workspaceMenuTarget = null }) {
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DshColors.bgLayer1)
                    .border(0.5.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                    .padding(8.dp),
            ) {
                Text(
                    text = wsMenu,
                    color = DshColors.labelTertiary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
                val wsIndex = workspaceRows.indexOf(wsMenu)
                if (wsIndex > 0) {
                    SessionMenuRow("上移") {
                        workspaceMenuTarget = null
                        renameScope.launch {
                            try {
                                onMoveWorkspace(wsMenu, workspaceRows[wsIndex - 1])
                            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                workspaceMoveError = t.message ?: "上移失败"
                            }
                        }
                    }
                }
                if (wsIndex >= 0 && wsIndex < workspaceRows.lastIndex) {
                    SessionMenuRow("下移") {
                        workspaceMenuTarget = null
                        renameScope.launch {
                            try {
                                onMoveWorkspace(wsMenu, workspaceRows.getOrNull(wsIndex + 2))
                            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                workspaceMoveError = t.message ?: "下移失败"
                            }
                        }
                    }
                }
                if (workspaceMoveError != null) {
                    Text(
                        "移动失败：$workspaceMoveError",
                        color = DshColors.error,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                SessionMenuRow("重命名工作区") {
                    workspaceMenuTarget = null
                    workspaceRenameTarget = wsMenu
                    workspaceRenameText = wsMenu
                    workspaceRenameError = null
                }
                SessionMenuRow("删除工作区") {
                    workspaceMenuTarget = null
                    workspaceDeleteTarget = wsMenu
                    workspaceDeleteError = null
                }
            }
        }
    }
    val wsRename = workspaceRenameTarget
    if (wsRename != null) {
        Dialog(onDismissRequest = { if (!workspaceBusy) workspaceRenameTarget = null }) {
            Column(
                modifier = Modifier
                    .width(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DshColors.bgLayer1)
                    .border(0.5.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text("重命名工作区", color = DshColors.labelPrimary, fontSize = 15.sp, lineHeight = 21.sp)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DshColors.bgLayer2)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = workspaceRenameText,
                        onValueChange = { workspaceRenameText = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (workspaceRenameError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("重命名失败：$workspaceRenameError", color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, enabled = !workspaceBusy) { workspaceRenameTarget = null }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!workspaceBusy && workspaceRenameText.isNotBlank()) DshColors.accent else DshColors.bgLayer3)
                            .clickable(role = Role.Button, enabled = !workspaceBusy && workspaceRenameText.isNotBlank()) {
                                Log.i("DshWorkspace", "rename dialog save click: name=$wsRename new=${workspaceRenameText.trim()}")
                                workspaceBusy = true
                                workspaceRenameError = null
                                renameScope.launch {
                                    try {
                                        onRenameWorkspace(wsRename, workspaceRenameText.trim())
                                        workspaceRenameTarget = null
                                    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                        Log.w("DshWorkspace", "workspace/rename failed: ${t.javaClass.simpleName}: ${t.message}")
                                        workspaceRenameError = t.message ?: "重命名失败"
                                    }
                                    workspaceBusy = false
                                }
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("保存", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
    val wsDelete = workspaceDeleteTarget
    if (wsDelete != null) {
        Dialog(onDismissRequest = { if (!workspaceBusy) workspaceDeleteTarget = null }) {
            Column(
                modifier = Modifier
                    .width(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DshColors.bgLayer1)
                    .border(0.5.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text("删除工作区？", color = DshColors.labelPrimary, fontSize = 15.sp, lineHeight = 21.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "将把“$wsDelete”从工作区列表中移除。文件夹与会话记录会保留，其会话将显示在“未分组”下。",
                    color = DshColors.labelSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                if (workspaceDeleteError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("删除失败：$workspaceDeleteError", color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, enabled = !workspaceBusy) { workspaceDeleteTarget = null }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DshColors.error)
                            .clickable(role = Role.Button, enabled = !workspaceBusy) {
                                workspaceBusy = true
                                workspaceDeleteError = null
                                renameScope.launch {
                                    try {
                                        onDeleteWorkspace(wsDelete)
                                        workspaceDeleteTarget = null
                                    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                        workspaceDeleteError = t.message ?: "删除失败"
                                    }
                                    workspaceBusy = false
                                }
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("删除", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
    if (addWorkspaceOpen) {
        Dialog(onDismissRequest = { if (!addWorkspaceBusy) addWorkspaceOpen = false }) {
            Column(
                modifier = Modifier
                    .width(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DshColors.bgLayer1)
                    .border(0.5.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text("添加工作区", color = DshColors.labelPrimary, fontSize = 15.sp, lineHeight = 21.sp)
                Spacer(Modifier.height(8.dp))
                Text("Host 上的文件夹绝对路径", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DshColors.bgLayer2)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = addWorkspacePath,
                        onValueChange = { addWorkspacePath = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "路径需已存在于运行 Host 的机器上；只会注册工作区，不会创建或移动文件夹。",
                    color = DshColors.labelTertiary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                )
                if (addWorkspaceError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("添加失败：$addWorkspaceError", color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, enabled = !addWorkspaceBusy) { addWorkspaceOpen = false }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!addWorkspaceBusy && addWorkspacePath.isNotBlank()) DshColors.accent else DshColors.bgLayer3)
                            .clickable(role = Role.Button, enabled = !addWorkspaceBusy && addWorkspacePath.isNotBlank()) {
                                val path = addWorkspacePath.trim()
                                addWorkspaceBusy = true
                                addWorkspaceError = null
                                Log.i("DshWorkspace", "add workspace dialog submit: path=$path")
                                renameScope.launch {
                                    try {
                                        val title = onAddWorkspace(path)
                                        Log.i("DshWorkspace", "add workspace ok: title=$title")
                                        addWorkspacePath = ""
                                        addWorkspaceOpen = false
                                    } catch (t: Throwable) {
                                        if (t is kotlinx.coroutines.CancellationException) { throw t }
                                        Log.w("DshWorkspace", "workspace/create failed: ${t.javaClass.simpleName}: ${t.message}")
                                        addWorkspaceError = t.message ?: "添加工作区失败"
                                    }
                                    addWorkspaceBusy = false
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
private fun SessionMenuRow(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(label, color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun BrandHeader(onClose: () -> Unit, onNewChat: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(24.dp)) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 8.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onNewChat),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = DshBrand.whale,
                contentDescription = null,
                tint = DshColors.labelPrimary,
                modifier = Modifier.width(24.dp).height(17.66.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "deepseek",
                color = DshColors.labelPrimary,
                fontSize = 22.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
            )
            Spacer(Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .border(1.dp, DshColors.labelPrimary.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "HARNESS",
                    color = DshColors.labelPrimary,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = DshIcons.panelLeftOutlineRegular,
                contentDescription = "收起侧边栏",
                tint = DshColors.labelSecondary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun NewChatButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .height(38.dp)
            .clip(shape)
            .background(NewSessionFill)
            .border(1.dp, DshColors.borderL3, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = DshIcons.newChatOutlineMedium,
                contentDescription = "新会话",
                tint = DshColors.labelPrimary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "新会话",
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun NavSection(
    onAutomationClick: () -> Unit = {},
    onPluginsClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 3.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        NavRow(DshIcons.pluginPinwheelOutlineRegular, "插件", onClick = onPluginsClick)
        NavRow(DshIcons.clockOutlineRegular, "自动化任务", pinned = true, onClick = onAutomationClick)
        NavRow(DshIcons.appsAddOutlineRegular, "更多", onClick = onMoreClick)
    }
}

@Composable
private fun NavRow(icon: ImageVector, label: String, pinned: Boolean = false, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 9.dp, end = 38.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = DshColors.labelPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
        }
        if (pinned) {
            Box(
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 3.dp).size(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = DshIcons.pinFillRegular,
                    contentDescription = "从侧边栏取消固定自动化任务",
                    tint = DshColors.labelCaption,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun WorkspaceHeader(
    searchOpen: Boolean = false,
    showArchived: Boolean = false,
    query: String = "",
    onSearchClick: () -> Unit = {},
    onQueryChange: (String) -> Unit = {},
    onAddWorkspaceClick: () -> Unit = {},
    onViewOptionsClick: () -> Unit = {},
) {
    Box(Modifier.fillMaxWidth().height(36.dp)) {
        if (searchOpen) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp, end = 102.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(DshIcons.searchOutlineRegular, contentDescription = null, tint = DshColors.labelSecondary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("搜索会话", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Text(
                text = "工作区",
                color = DshColors.labelTertiary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp),
            )
        }
        Row(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 1.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            HeaderIcon(DshIcons.searchOutlineRegular, "搜索会话", onClick = onSearchClick)
            HeaderIcon(
                DshIcons.slidersTwoOutlineRegular,
                if (showArchived) "隐藏已归档会话" else "显示已归档会话",
                onClick = onViewOptionsClick,
            )
            HeaderIcon(DshIcons.projectAddOutlineRegular, "添加工作区", onClick = onAddWorkspaceClick)
        }
    }
}

@Composable
private fun HeaderIcon(icon: ImageVector, description: String, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = DshColors.labelSecondary, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun WorkspaceAndSessions(
    modifier: Modifier = Modifier,
    sessions: List<SidebarSessionItem>,
    archivedSessions: List<SidebarSessionItem> = emptyList(),
    showArchived: Boolean = false,
    onToggleArchived: () -> Unit = {},
    pinnedSessionIds: List<String> = emptyList(),
    selectedSessionId: String? = null,
    onSessionClick: (String) -> Unit = {},
    snippets: Map<String, String> = emptyMap(),
    onOpenMenu: (SidebarSessionItem) -> Unit = {},
    workspaces: List<String> = SIDEBAR_WORKSPACES,
    defaultWorkspace: String? = null,
    onWorkspaceMenu: (String) -> Unit = {},
    onWorkspaceNewChat: (String) -> Unit = {},
    activeWorkspace: String? = null,
    workspaceFilteredEmpty: Boolean = false,
    onWorkspaceClick: (String) -> Unit = {},
) {
    val pinnedSet = pinnedSessionIds.toSet()
    val defaultName = defaultWorkspace ?: workspaces.lastOrNull()
    Column(modifier.verticalScroll(rememberScrollState())) {
        workspaces.forEachIndexed { index, name ->
            if (index > 0) Spacer(Modifier.height(4.dp))
            WorkspaceRow(
                name,
                isDefault = name == defaultName,
                selected = name == activeWorkspace,
                onClick = { onWorkspaceClick(name) },
                onMenu = { onWorkspaceMenu(name) },
                onNewChat = { onWorkspaceNewChat(name) },
            )
        }
        if (workspaceFilteredEmpty) {
            Text(
                "该工作区内没有会话。再次点击该工作区可清除筛选。",
                color = DshColors.labelTertiary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
            )
            Text(
                "清除筛选",
                color = DshColors.accent,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button) { activeWorkspace?.let(onWorkspaceClick) }
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
        sessions.forEach { item ->
            Spacer(Modifier.height(2.dp))
            SessionRow(
                item.title,
                selected = item.id == selectedSessionId,
                snippet = snippets[item.id],
                pinned = item.id in pinnedSet,
                onClick = { onSessionClick(item.id) },
                onOpenMenu = { onOpenMenu(item) },
            )
        }
        if (archivedSessions.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onToggleArchived),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = if (showArchived) "已归档（${archivedSessions.size}）· 收起" else "已归档（${archivedSessions.size}）",
                    color = DshColors.labelTertiary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
            if (showArchived) {
                archivedSessions.forEach { item ->
                    Spacer(Modifier.height(2.dp))
                    SessionRow(
                        item.title,
                        selected = item.id == selectedSessionId,
                        snippet = null,
                        pinned = false,
                        archived = true,
                        onClick = { onSessionClick(item.id) },
                        onOpenMenu = { onOpenMenu(item) },
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WorkspaceRow(
    name: String,
    isDefault: Boolean,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onMenu: () -> Unit = {},
    onNewChat: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) DshColors.bgLayer2 else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 9.dp, end = if (isDefault) 64.dp else 36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isDefault) DshIcons.folderOpenRegular else DshIcons.folderCloseRegular,
                contentDescription = null,
                tint = if (isDefault) DshColors.accent else DshColors.labelTertiary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = name,
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            RowIcon(DshIcons.ellipsisOutlineRegular, "工作区“$name”的操作", onClick = onMenu)
            if (isDefault) {
                RowIcon(DshIcons.newChatOutlineRegular, "在“$name”中新建会话", onClick = onNewChat)
            }
        }
    }
}

@Composable
private fun RowIcon(icon: ImageVector, description: String, onClick: () -> Unit = {}) {
    Box(Modifier.size(24.dp).clip(RoundedCornerShape(4.dp)).clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = description, tint = DshColors.labelTertiary, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SessionRow(
    title: String,
    selected: Boolean,
    snippet: String? = null,
    pinned: Boolean = false,
    archived: Boolean = false,
    onClick: () -> Unit = {},
    onOpenMenu: (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (snippet == null) 32.dp else 46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) DshColors.interactiveHover else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        if (pinned) {
            Icon(
                imageVector = DshIcons.pinFillRegular,
                contentDescription = "已置顶",
                tint = DshColors.labelTertiary,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp).size(12.dp),
            )
        }
        if (snippet == null) {
            Text(
                text = title,
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 34.dp, end = 36.dp),
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 34.dp, end = 36.dp),
            ) {
                Text(
                    text = title,
                    color = DshColors.labelPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = snippet,
                    color = DshColors.labelTertiary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 7.dp)
                .size(24.dp)
                .clickable(role = Role.Button, enabled = onOpenMenu != null) { onOpenMenu?.invoke() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = DshIcons.ellipsisOutlineRegular,
                contentDescription = "会话“$title”的操作",
                tint = DshColors.labelTertiary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun BottomMoreRow(onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = DshIcons.ellipsisOutlineRegular,
            contentDescription = "账号菜单",
            tint = DshColors.labelPrimary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text("更多", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp)
    }
}
