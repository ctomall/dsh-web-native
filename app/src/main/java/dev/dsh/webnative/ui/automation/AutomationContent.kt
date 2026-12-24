package dev.dsh.webnative.ui.automation

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.dsh.webnative.data.DshApiClient
import dev.dsh.webnative.data.DshConnection
import dev.dsh.webnative.data.DshScheduleItem
import dev.dsh.webnative.data.DshScheduleHistoryRecord
import dev.dsh.webnative.ui.chat.ChatUiState
import dev.dsh.webnative.ui.chat.SidebarOpener
import dev.dsh.webnative.ui.icons.DshIcons
import dev.dsh.webnative.ui.theme.DshColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Immutable
private data class AutomationRecommendation(
    val title: String,
    val description: String,
    val schedule: String,
    val icon: ImageVector,
)

private val AUTOMATION_RECOMMENDATIONS = listOf(
    AutomationRecommendation(
        "每日简报", "汇总工作区最近的变化和待跟进的事，列出今天先做什么。", "工作日 9:00", Icons.Outlined.WbSunny,
    ),
    AutomationRecommendation(
        "每周回顾", "回顾自己这周在工作区做的事，列出没收尾的事和下周先做什么。", "周五 16:00", Icons.Outlined.DateRange,
    ),
    AutomationRecommendation(
        "Issue 扫描", "把新开的 issue 分成 bug、需求、提问，标出重复的和需要回复的。", "工作日 10:00", Icons.Outlined.TrackChanges,
    ),
    AutomationRecommendation(
        "插件兼容检查", "DSH 出新版本时，检查已装的插件和自己做的插件要不要改。", "每天 10:00", Icons.Outlined.Extension,
    ),
    AutomationRecommendation(
        "主题和论文追踪", "搜索关注主题的新消息和 arXiv 新论文，各列几条要点。", "每天 9:00", Icons.Outlined.MenuBook,
    ),
    AutomationRecommendation(
        "分支和 worktree 清理", "列出 PR 已合并或关闭的本地分支和 worktree，确认后再删。", "周五 17:00", Icons.Outlined.AccountTree,
    ),
    AutomationRecommendation(
        "天气和出行", "今天和接下来三天的天气，要带伞或加衣时提一句。", "每天 7:30", Icons.Outlined.Cloud,
    ),
    AutomationRecommendation(
        "一周运动计划", "按目标和每周能练的日子排好下周的运动计划。", "周日 20:00", Icons.Outlined.FitnessCenter,
    ),
)

private val FILTER_TABS = listOf("已开启", "已暂停", "已结束", "全部")

/**
 * The DSH mobile automation-tasks page (empty "已开启" state), reproduced from
 * the live DOM measured at 390×844 (`docs/reference/measurements/automation-metrics.json`).
 */
@Composable
fun AutomationContent(state: ChatUiState, connection: DshConnection? = null, onStateChange: (ChatUiState) -> Unit) {
    var filterIndex by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    val filtered = if (query.isBlank()) {
        AUTOMATION_RECOMMENDATIONS
    } else {
        AUTOMATION_RECOMMENDATIONS.filter {
            it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
        }
    }
    var tasks by remember { mutableStateOf<List<DshScheduleItem>?>(null) }
    var tasksError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(connection) {
        val conn = connection ?: return@LaunchedEffect
        try {
            val list = DshApiClient(conn).scheduleList()
            tasks = list
            tasksError = null
            Log.i(
                "DshAutomation",
                "schedule/list ok: total=${list.size} statuses=${list.groupingBy { it.status }.eachCount()}",
            )
        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
            tasksError = t.message ?: "读取自动化任务失败"
            Log.w("DshAutomation", "schedule/list failed: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
    // Auto refresh: poll schedule/list every 10s while the automation page is composed.
    LaunchedEffect(connection) {
        val conn = connection ?: return@LaunchedEffect
        while (true) {
            delay(10_000)
            try {
                val list = DshApiClient(conn).scheduleList()
                if (list != tasks) {
                    tasks = list
                    tasksError = null
                    Log.i("DshAutomation", "schedule/list auto-refresh: total=${list.size}")
                }
            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                Log.w("DshAutomation", "schedule/list auto-refresh failed: ${t.javaClass.simpleName}: ${t.message}")
            }
        }
    }
    val shownTasks = tasks.orEmpty().filter { item ->
        val statusOk = when (filterIndex) {
            0 -> item.status == "active"
            1 -> item.status == "paused"
            2 -> item.status != "active" && item.status != "paused"
            else -> true
        }
        val queryOk = query.isBlank() ||
            item.title.contains(query, ignoreCase = true) ||
            item.prompt.contains(query, ignoreCase = true)
        statusOk && queryOk
    }
    var selectedTask by remember { mutableStateOf<DshScheduleItem?>(null) }
    var taskNotice by remember { mutableStateOf<String?>(null) }
    var taskBusy by remember { mutableStateOf(false) }
    var historyTaskId by remember { mutableStateOf<String?>(null) }
    var historyTaskTitle by remember { mutableStateOf("") }
    var historyRecords by remember { mutableStateOf<List<DshScheduleHistoryRecord>>(emptyList()) }
    var historyError by remember { mutableStateOf<String?>(null) }
    var historyLoading by remember { mutableStateOf(false) }
    var historyNote by remember { mutableStateOf<String?>(null) }
    var historyMoreBusy by remember { mutableStateOf(false) }
    var historyAtEnd by remember { mutableStateOf(false) }
    var historyMoreError by remember { mutableStateOf<String?>(null) }
    val taskScope = rememberCoroutineScope()
    var createOpen by remember { mutableStateOf(false) }
    var createTitle by remember { mutableStateOf("") }
    var createPrompt by remember { mutableStateOf("") }
    var createEvery by remember { mutableStateOf(0) }
    var createToCurrent by remember { mutableStateOf(false) }
    var createTimeZone by remember { mutableStateOf("Asia/Shanghai") }
    var createCron by remember { mutableStateOf("") }
    var createAfterSeconds by remember { mutableStateOf("600") }
    var createAt by remember {
        mutableStateOf(
            java.time.OffsetDateTime.now().plusHours(24).withNano(0)
                .format(java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        )
    }
    var createRrule by remember { mutableStateOf(defaultRruleText()) }
    var createNotice by remember { mutableStateOf<String?>(null) }
    var createBusy by remember { mutableStateOf(false) }
    var editTask by remember { mutableStateOf<DshScheduleItem?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editPrompt by remember { mutableStateOf("") }
    var editNotice by remember { mutableStateOf<String?>(null) }
    var editBusy by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(DshColors.bgBase)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 9.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(48.dp))
            Spacer(Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "自动化任务",
                    color = DshColors.labelPrimary,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                NewAutomationActions(onNew = { createOpen = true; createNotice = null })
            }
            Spacer(Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).heightIn(min = 28.dp),
            ) {
                FILTER_TABS.forEachIndexed { index, label ->
                    Box(
                        modifier = Modifier
                            .heightIn(min = 28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (index == filterIndex) Color.White.copy(alpha = 0.08f) else Color.Transparent,
                            )
                            .selectable(selected = filterIndex == index, role = Role.Tab) { filterIndex = index }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            color = if (index == filterIndex) DshColors.labelPrimary else DshColors.labelTertiary,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            AutomationSearchField(query) { query = it }
            Spacer(Modifier.height(16.dp))

            if (shownTasks.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    shownTasks.forEach { task ->
                        AutomationTaskCard(task) {
                            selectedTask = task
                            taskNotice = null
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    EmptyAutomationIllustration()
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = when (filterIndex) {
                            0 -> "没有已开启的自动化任务"
                            1 -> "没有已暂停的自动化任务"
                            2 -> "没有已结束的自动化任务"
                            else -> "还没有自动化任务"
                        },
                        color = DshColors.labelTertiary,
                        fontSize = 14.sp,
                        lineHeight = 22.4.sp,
                    )
                    Spacer(Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { createOpen = true; createNotice = null }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("新建自动化任务", color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                }
            }
            if (tasksError != null) {
                Spacer(Modifier.height(8.dp))
                Text("读取失败：$tasksError", color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "推荐",
                color = DshColors.labelTertiary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            )
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                filtered.forEach { item ->
                    AutomationRecommendationRow(item) {
                        createTitle = item.title
                        createPrompt = item.description
                        val rule = automationRecommendationRrule(item.schedule)
                        if (rule != null) {
                            createEvery = 6
                            createRrule = rule
                        }
                        createNotice = null
                        createOpen = true
                    }
                }
            }
            Spacer(Modifier.height(48.dp))
        }
        SidebarOpener(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 11.dp),
            onClick = { onStateChange(state.toggleSidebar()) },
        )
    }
    val dialogTask = selectedTask
    if (dialogTask != null) {
        Dialog(onDismissRequest = { if (!taskBusy) selectedTask = null }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        dialogTask.title.ifBlank { "（未命名）" },
                        color = DshColors.labelPrimary,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        when (dialogTask.status) {
                            "active" -> "已开启"
                            "paused" -> "已暂停"
                            else -> "已结束"
                        },
                        color = DshColors.labelTertiary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    dialogTask.prompt.ifBlank { "（无指令）" },
                    color = DshColors.labelSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(dialogTask.schedule, color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    dialogTask.id,
                    color = DshColors.labelTertiary,
                    fontSize = 10.sp,
                    lineHeight = 15.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                )
                if (taskNotice != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        taskNotice.orEmpty(),
                        color = if (taskNotice?.contains("失败") == true) DshColors.error else DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, DshColors.borderL3, RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, enabled = !taskBusy) {
                                val conn = connection
                                if (conn != null) {
                                    taskBusy = true
                                    taskNotice = null
                                    taskScope.launch {
                                        try {
                                            DshApiClient(conn).scheduleRun(dialogTask.id)
                                            taskNotice = "已触发运行"
                                            Log.i("DshAutomation", "schedule/run ok: ${dialogTask.id}")
                                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            taskNotice = "运行失败：${t.message ?: "未知错误"}"
                                            Log.w("DshAutomation", "schedule/run failed: ${t.javaClass.simpleName}: ${t.message}")
                                        }
                                        taskBusy = false
                                    }
                                }
                            }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("立即运行", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, DshColors.borderL3, RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, enabled = !taskBusy) {
                                historyTaskId = dialogTask.id
                                historyTaskTitle = dialogTask.title
                                historyRecords = emptyList()
                                historyError = null
                                historyNote = null
                                historyLoading = true
                                historyMoreBusy = false
                                historyAtEnd = false
                                historyMoreError = null
                                selectedTask = null
                                val conn = connection
                                if (conn != null) {
                                    taskScope.launch {
                                        try {
                                            val history = DshApiClient(conn).scheduleHistory(dialogTask.id, 20)
                                            historyRecords = history.records
                                            historyAtEnd = history.records.isEmpty()
                                            val notes = buildList {
                                                if (history.earlierRecordsUnavailable) add("更早记录不可用")
                                                if (history.earlierRecordsPruned) add("更早记录已被清理")
                                                if (history.retentionDays > 0 || history.retentionRecords > 0) {
                                                    add("保留 ${history.retentionDays} 天 / ${history.retentionRecords} 条")
                                                }
                                            }
                                            historyNote = notes.joinToString(" · ").ifBlank { null }
                                            Log.i(
                                                "DshAutomation",
                                                "schedule/history ok: ${dialogTask.id} records=${history.records.size} " +
                                                    "pruned=${history.earlierRecordsPruned} unavailable=${history.earlierRecordsUnavailable} " +
                                                    "retention=${history.retentionDays}d/${history.retentionRecords}",
                                            )
                                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            historyError = "读取历史失败：${t.message ?: "未知错误"}"
                                            Log.w("DshAutomation", "schedule/history failed: ${t.javaClass.simpleName}: ${t.message}")
                                        }
                                        historyLoading = false
                                    }
                                } else {
                                    historyLoading = false
                                }
                            }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("历史", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, DshColors.borderL3, RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, enabled = !taskBusy) {
                                editTask = dialogTask
                                editTitle = dialogTask.title
                                editPrompt = dialogTask.prompt
                                editNotice = null
                                selectedTask = null
                            }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("编辑", color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DshColors.error)
                            .clickable(role = Role.Button, enabled = !taskBusy) {
                                val conn = connection
                                if (conn != null) {
                                    taskBusy = true
                                    taskNotice = null
                                    taskScope.launch {
                                        try {
                                            DshApiClient(conn).scheduleDelete(dialogTask.id)
                                            Log.i("DshAutomation", "schedule/edit delete ok: ${dialogTask.id}")
                                            val refreshed = DshApiClient(conn).scheduleList()
                                            tasks = refreshed
                                            Log.i("DshAutomation", "schedule/list ok after delete: total=${refreshed.size}")
                                            selectedTask = null
                                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            taskNotice = "删除失败：${t.message ?: "未知错误"}"
                                            Log.w("DshAutomation", "schedule/edit delete failed: ${t.javaClass.simpleName}: ${t.message}")
                                        }
                                        taskBusy = false
                                    }
                                }
                            }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("删除", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, enabled = !taskBusy) { selectedTask = null }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("关闭", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
    val historyId = historyTaskId
    if (historyId != null) {
        Dialog(onDismissRequest = { historyTaskId = null }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Text("交付历史", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Text(
                    historyTaskTitle.ifBlank { historyId },
                    color = DshColors.labelSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                if (historyLoading) {
                    Text("加载中…", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                } else if (historyError != null) {
                    Text(historyError.orEmpty(), color = DshColors.error, fontSize = 12.sp, lineHeight = 18.sp)
                } else if (historyRecords.isEmpty()) {
                    Text("暂无交付记录", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        historyRecords.forEach { rec ->
                            val jumpTo = rec.targetSessionId
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DshColors.bgLayer2)
                                    .clickable(role = Role.Button, enabled = jumpTo.isNotBlank()) {
                                        historyTaskId = null
                                        Log.i("DshAutomation", "history open target session: $jumpTo")
                                        onStateChange(state.selectSession(jumpTo))
                                    }
                                    .padding(10.dp),
                            ) {
                                Text(
                                    formatHistoryTime(rec.deliveredAt.ifBlank { rec.scheduledAt }),
                                    color = DshColors.labelPrimary,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                )
                                if (rec.prompt.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        rec.prompt,
                                        color = DshColors.labelSecondary,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "→ ${rec.targetSessionId.ifBlank { "—" }}",
                                    color = DshColors.labelTertiary,
                                    fontSize = 10.sp,
                                    lineHeight = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (rec.messageId.isNotBlank()) {
                                    Text(
                                        "消息 ${rec.messageId}",
                                        color = DshColors.labelTertiary,
                                        fontSize = 10.sp,
                                        lineHeight = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
                if (!historyLoading && historyError == null && historyRecords.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    if (historyMoreBusy) {
                        Text("加载更多…", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                    } else if (historyMoreError != null) {
                        Text(historyMoreError.orEmpty(), color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                    } else if (historyAtEnd) {
                        Text("没有更早的记录了", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                    } else {
                        Box(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, DshColors.borderL3, RoundedCornerShape(10.dp))
                                .clickable(role = Role.Button) {
                                    val conn = connection
                                    val last = historyRecords.lastOrNull()?.messageId
                                    if (conn != null && !last.isNullOrBlank() && !historyMoreBusy) {
                                        historyMoreBusy = true
                                        historyMoreError = null
                                        taskScope.launch {
                                            try {
                                                val more = DshApiClient(conn).scheduleHistory(historyId, 20, before = last)
                                                if (more.records.isEmpty()) {
                                                    historyAtEnd = true
                                                } else {
                                                    historyRecords = historyRecords + more.records
                                                    historyAtEnd = more.records.size < 20
                                                }
                                                Log.i(
                                                    "DshAutomation",
                                                    "schedule/history more ok: $historyId added=${more.records.size} total=${historyRecords.size}",
                                                )
                                            } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                                historyMoreError = "加载失败：${t.message ?: "未知错误"}"
                                                Log.w("DshAutomation", "schedule/history more failed: ${t.javaClass.simpleName}: ${t.message}")
                                            }
                                            historyMoreBusy = false
                                        }
                                    }
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("加载更早的交付记录", color = DshColors.labelPrimary, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
                if (historyNote != null && !historyLoading) {
                    Spacer(Modifier.height(4.dp))
                    Text(historyNote.orEmpty(), color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier.height(32.dp).clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button) { historyTaskId = null }.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("关闭", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
    if (createOpen) {
        Dialog(onDismissRequest = { if (!createBusy) createOpen = false }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Text("新建自动化任务", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                Text("标题", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = createTitle,
                        onValueChange = { createTitle = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("指令（发送给会话的 prompt）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(10.dp),
                    contentAlignment = Alignment.TopStart,
                ) {
                    BasicTextField(
                        value = createPrompt,
                        onValueChange = { createPrompt = it },
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("频率", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("每小时", "每天 09:00", "每周一 09:00", "自定义").forEachIndexed { index, label ->
                        Box(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (createEvery == index) DshColors.accent else DshColors.bgLayer2)
                                .selectable(
                                    selected = createEvery == index,
                                    enabled = !createBusy,
                                    role = Role.RadioButton,
                                ) { createEvery = index }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                color = if (createEvery == index) Color.White else DshColors.labelPrimary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(4 to "之后", 5 to "定点", 6 to "RRULE").forEach { (index, label) ->
                        Box(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (createEvery == index) DshColors.accent else DshColors.bgLayer2)
                                .selectable(
                                    selected = createEvery == index,
                                    enabled = !createBusy,
                                    role = Role.RadioButton,
                                ) { createEvery = index }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                color = if (createEvery == index) Color.White else DshColors.labelPrimary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }
                if (createEvery == 3) {
                    Spacer(Modifier.height(8.dp))
                    Text("Cron 表达式（分 时 日 月 周）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicTextField(
                            value = createCron,
                            onValueChange = { createCron = it },
                            singleLine = true,
                            textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                            cursorBrush = SolidColor(DshColors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (createEvery in 1..3) {
                    Spacer(Modifier.height(8.dp))
                    Text("时区", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("上海" to "Asia/Shanghai", "东京" to "Asia/Tokyo", "UTC" to "UTC").forEach { (label, zone) ->
                            Box(
                                modifier = Modifier
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (createTimeZone == zone) DshColors.accent else DshColors.bgLayer2)
                                    .selectable(
                                        selected = createTimeZone == zone,
                                        enabled = !createBusy,
                                        role = Role.RadioButton,
                                    ) { createTimeZone = zone }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    label,
                                    color = if (createTimeZone == zone) Color.White else DshColors.labelPrimary,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                )
                            }
                        }
                    }
                }
                if (createEvery == 4) {
                    Spacer(Modifier.height(8.dp))
                    Text("延迟秒数（正安全整数）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicTextField(
                            value = createAfterSeconds,
                            onValueChange = { createAfterSeconds = it },
                            singleLine = true,
                            textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                            cursorBrush = SolidColor(DshColors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (createEvery == 5) {
                    Spacer(Modifier.height(8.dp))
                    Text("指定时刻（ISO 8601，含时区）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicTextField(
                            value = createAt,
                            onValueChange = { createAt = it },
                            singleLine = true,
                            textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                            cursorBrush = SolidColor(DshColors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (createEvery == 6) {
                    Spacer(Modifier.height(8.dp))
                    Text("RRULE（DTSTART 一行 + RRULE 一行）", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(86.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(10.dp),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        BasicTextField(
                            value = createRrule,
                            onValueChange = { createRrule = it },
                            textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                            cursorBrush = SolidColor(DshColors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                val targetSessionId = state.selectedSessionId
                if (!targetSessionId.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("目标会话", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("新会话（默认）" to false, "当前会话" to true).forEach { (label, toCurrent) ->
                            Box(
                                modifier = Modifier
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (createToCurrent == toCurrent) DshColors.accent else DshColors.bgLayer2)
                                    .selectable(
                                        selected = createToCurrent == toCurrent,
                                        enabled = !createBusy,
                                        role = Role.RadioButton,
                                    ) { createToCurrent = toCurrent }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    label,
                                    color = if (createToCurrent == toCurrent) Color.White else DshColors.labelPrimary,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                )
                            }
                        }
                    }
                    if (createToCurrent) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "→ $targetSessionId",
                            color = DshColors.labelTertiary,
                            fontSize = 10.sp,
                            lineHeight = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (createNotice != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(createNotice.orEmpty(), color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier.height(32.dp).clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button, enabled = !createBusy) { createOpen = false }.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!createBusy && createTitle.isNotBlank() && createPrompt.isNotBlank() && (createEvery != 3 || createCron.isNotBlank()) && (createEvery != 4 || ((createAfterSeconds.trim().toLongOrNull() ?: 0L) > 0L)) && (createEvery != 5 || createAt.isNotBlank()) && (createEvery != 6 || createRrule.isNotBlank())) DshColors.accent else DshColors.bgLayer3)
                            .clickable(role = Role.Button, enabled = !createBusy && createTitle.isNotBlank() && createPrompt.isNotBlank() && (createEvery != 3 || createCron.isNotBlank()) && (createEvery != 4 || ((createAfterSeconds.trim().toLongOrNull() ?: 0L) > 0L)) && (createEvery != 5 || createAt.isNotBlank()) && (createEvery != 6 || createRrule.isNotBlank())) {
                                val conn = connection
                                if (conn != null) {
                                    createBusy = true
                                    createNotice = null
                                    taskScope.launch {
                                        try {
                                            val timing = when (createEvery) {
                                                1 -> org.json.JSONObject().put("kind", "daily").put(
                                                    "daily",
                                                    org.json.JSONObject().put("time", "09:00:00").put("time_zone", createTimeZone),
                                                )
                                                2 -> org.json.JSONObject().put("kind", "weekly").put(
                                                    "weekly",
                                                    org.json.JSONObject().put("time", "09:00:00").put("time_zone", createTimeZone)
                                                        .put("weekdays", org.json.JSONArray().put(1)),
                                                )
                                                3 -> org.json.JSONObject().put("kind", "cron").put(
                                                    "cron",
                                                    org.json.JSONObject().put("expression", createCron.trim().replace('＊', '*')).put("time_zone", createTimeZone),
                                                )
                                                4 -> org.json.JSONObject().put("kind", "after")
                                                    .put("after_seconds", createAfterSeconds.trim().toLongOrNull() ?: 0L)
                                                5 -> org.json.JSONObject().put("kind", "at").put("at", createAt.trim())
                                                6 -> org.json.JSONObject().put("kind", "rrule").put("rrule", createRrule.trim())
                                                else -> org.json.JSONObject().put("kind", "every").put("every_seconds", 3600)
                                            }
                                            val target = if (createToCurrent) {
                                                state.selectedSessionId?.takeIf { it.isNotBlank() }?.let {
                                                    org.json.JSONObject().put("kind", "session").put("sessionId", it)
                                                }
                                            } else null
                                            val id = DshApiClient(conn).scheduleCreate(createTitle.trim(), createPrompt.trim(), timing, target)
                                            Log.i("DshAutomation", "schedule/create ok: $id target=${target?.optString("sessionId") ?: "default"} tz=$createTimeZone")
                                            createOpen = false
                                            createTitle = ""
                                            createPrompt = ""
                                            createEvery = 0
                                            createToCurrent = false
                                            createTimeZone = "Asia/Shanghai"
                                            createCron = ""
                                            createAfterSeconds = "600"
                                            createAt = java.time.OffsetDateTime.now().plusHours(24).withNano(0)
                                                .format(java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                                            createRrule = defaultRruleText()
                                            val refreshed = DshApiClient(conn).scheduleList()
                                            tasks = refreshed
                                            Log.i("DshAutomation", "schedule/list ok after create: total=${refreshed.size}")
                                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            createNotice = "创建失败：${t.message ?: "未知错误"}"
                                            Log.w("DshAutomation", "schedule/create failed: ${t.javaClass.simpleName}: ${t.message}")
                                        }
                                        createBusy = false
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("创建", color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
    val editingTask = editTask
    if (editingTask != null) {
        Dialog(onDismissRequest = { if (!editBusy) editTask = null }) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DshColors.bgLayer1)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            ) {
                Text("编辑自动化任务", color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                Text("标题", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        singleLine = true,
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("指令", color = DshColors.labelTertiary, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2).padding(10.dp),
                    contentAlignment = Alignment.TopStart,
                ) {
                    BasicTextField(
                        value = editPrompt,
                        onValueChange = { editPrompt = it },
                        textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(DshColors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text("频率不变（此 dialog 只改标题与指令）", color = DshColors.labelTertiary, fontSize = 11.sp, lineHeight = 16.sp)
                if (editNotice != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(editNotice.orEmpty(), color = DshColors.error, fontSize = 11.sp, lineHeight = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier.height(32.dp).clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button, enabled = !editBusy) { editTask = null }.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("取消", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!editBusy && editTitle.isNotBlank() && editPrompt.isNotBlank()) DshColors.accent else DshColors.bgLayer3)
                            .clickable(role = Role.Button, enabled = !editBusy && editTitle.isNotBlank() && editPrompt.isNotBlank()) {
                                val conn = connection
                                if (conn != null) {
                                    editBusy = true
                                    editNotice = null
                                    taskScope.launch {
                                        try {
                                            DshApiClient(conn).scheduleUpdate(editingTask.id, editTitle.trim(), editPrompt.trim())
                                            Log.i("DshAutomation", "schedule/edit update ok: ${editingTask.id}")
                                            val refreshed = DshApiClient(conn).scheduleList()
                                            tasks = refreshed
                                            Log.i("DshAutomation", "schedule/list ok after edit: total=${refreshed.size}")
                                            editTask = null
                                        } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
                                            editNotice = "保存失败：${t.message ?: "未知错误"}"
                                            Log.w("DshAutomation", "schedule/edit update failed: ${t.javaClass.simpleName}: ${t.message}")
                                        }
                                        editBusy = false
                                    }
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
}

@Composable
private fun NewAutomationActions(onNew: () -> Unit = {}) {
    Row(
        modifier = Modifier.height(32.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.buttonPrimaryFill),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.height(32.dp).clickable(role = Role.Button, onClick = onNew).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                DshIcons.plusOutlineMedium,
                contentDescription = null,
                tint = DshColors.buttonPrimaryText,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text("新建", color = DshColors.buttonPrimaryText, fontSize = 13.sp, lineHeight = 20.sp)
        }
        Box(modifier = Modifier.size(32.dp).clickable(role = Role.Button, onClick = onNew), contentAlignment = Alignment.Center) {
            Icon(
                DshIcons.chevronDownOutlineRegular,
                contentDescription = "选择创建方式",
            tint = DshColors.buttonPrimaryText,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private fun defaultRruleText(): String {
    val date = java.time.LocalDate.now().plusDays(1).toString().replace("-", "")
    return "DTSTART:${date}T090000Z\nRRULE:FREQ=DAILY;COUNT=1"
}

private fun formatHistoryTime(iso: String): String {
    if (iso.isBlank()) return "—"
    return try {
        val parser = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US)
        parser.timeZone = java.util.TimeZone.getTimeZone("UTC")
        val date = parser.parse(iso) ?: return iso
        java.text.SimpleDateFormat("yyyy/M/d HH:mm:ss", java.util.Locale.getDefault()).format(date)
    } catch (t: Throwable) {
            if (t is kotlinx.coroutines.CancellationException) { throw t }
        iso
    }
}

@Composable
private fun AutomationSearchField(query: String, onQueryChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, DshColors.borderL3, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(
                DshIcons.searchOutlineRegular,
                contentDescription = null,
                tint = DshColors.labelTertiary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        "搜索自动化任务",
                        color = DshColors.labelTertiary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 16.sp, lineHeight = 22.sp),
                    cursorBrush = SolidColor(DshColors.accent),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AutomationTaskCard(item: DshScheduleItem, onClick: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, DshColors.borderL3, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                item.title.ifBlank { "（未命名）" },
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                when (item.status) {
                    "active" -> "已开启"
                    "paused" -> "已暂停"
                    else -> "已结束"
                },
                color = DshColors.labelTertiary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            )
        }
        if (item.prompt.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                item.prompt,
                color = DshColors.labelTertiary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(item.schedule, color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun AutomationRecommendationRow(item: AutomationRecommendation, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.bgLayer2),
            contentAlignment = Alignment.Center,
        ) {
            Icon(item.icon, contentDescription = null, tint = DshColors.accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                item.title,
                color = DshColors.labelPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                item.description,
                color = DshColors.labelSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    DshIcons.clockOutlineRegular,
                    contentDescription = null,
                    tint = DshColors.labelTertiary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(item.schedule, color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
private fun EmptyAutomationIllustration() {
    Canvas(Modifier.size(110.dp)) {
        val w = size.width
        drawCircle(Color(0xFF26272B), radius = w * 0.30f, center = Offset(w * 0.52f, w * 0.56f))
        drawRoundRect(
            Color(0xFF3A3B3F),
            topLeft = Offset(w * 0.20f, w * 0.30f),
            size = Size(w * 0.46f, w * 0.46f),
            cornerRadius = CornerRadius(w * 0.08f),
        )
        drawRoundRect(
            Color(0xFF56575C),
            topLeft = Offset(w * 0.35f, w * 0.18f),
            size = Size(w * 0.43f, w * 0.57f),
            cornerRadius = CornerRadius(w * 0.05f),
        )
        for (i in 0..3) {
            drawRoundRect(
                Color(0xFF737478),
                topLeft = Offset(w * 0.41f, w * (0.27f + i * 0.085f)),
                size = Size(w * (if (i % 2 == 0) 0.29f else 0.20f), w * 0.035f),
                cornerRadius = CornerRadius(w * 0.018f),
            )
        }
        drawCircle(Color(0xFF34353A), radius = w * 0.14f, center = Offset(w * 0.70f, w * 0.66f))
        drawCircle(
            Color(0xFFB0B2B4),
            radius = w * 0.13f,
            center = Offset(w * 0.70f, w * 0.66f),
            style = Stroke(width = w * 0.028f),
        )
        drawLine(
            Color(0xFFB0B2B4),
            Offset(w * 0.70f, w * 0.66f),
            Offset(w * 0.70f, w * 0.58f),
            strokeWidth = w * 0.025f,
            cap = StrokeCap.Round,
        )
        drawLine(
            Color(0xFFB0B2B4),
            Offset(w * 0.70f, w * 0.66f),
            Offset(w * 0.76f, w * 0.70f),
            strokeWidth = w * 0.025f,
            cap = StrokeCap.Round,
        )
        val spark = Color(0xFF74757A)
        drawLine(spark, Offset(w * 0.80f, w * 0.11f), Offset(w * 0.80f, w * 0.17f), strokeWidth = w * 0.02f)
        drawLine(spark, Offset(w * 0.77f, w * 0.14f), Offset(w * 0.83f, w * 0.14f), strokeWidth = w * 0.02f)
        drawLine(spark, Offset(w * 0.18f, w * 0.24f), Offset(w * 0.18f, w * 0.29f), strokeWidth = w * 0.018f)
        drawLine(spark, Offset(w * 0.155f, w * 0.265f), Offset(w * 0.205f, w * 0.265f), strokeWidth = w * 0.018f)
        drawOval(Color(0xFF2E2F33), topLeft = Offset(w * 0.27f, w * 0.83f), size = Size(w * 0.46f, w * 0.035f))
    }
}
