package dev.dsh.webnative.ui.chat

import android.os.SystemClock
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.dsh.webnative.data.DshHistoryRecord
import dev.dsh.webnative.ui.icons.DshIcons
import dev.dsh.webnative.ui.theme.DshColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class TrajectoryKind { Reasoning, Tool }

data class TrajectoryEntry(
    val id: String,
    val kind: TrajectoryKind,
    val text: String,
    val detail: String = text,
)

private val WHITESPACE = Regex("\\s+")

private fun compactText(value: String): String = value.replace(WHITESPACE, " ").trim()

/** Derive the visible 轨迹 rows from the same real `session/page` event stream as the chat. */
fun buildTrajectoryEntries(records: List<DshHistoryRecord>): List<TrajectoryEntry> {
    if (records.isEmpty()) return emptyList()
    val sorted = records.sortedBy { it.seq }
    val results = HashMap<String, String>()
    for (record in sorted) {
        if (record.type != "tool/result") continue
        val message = record.data.optJSONObject("message") ?: continue
        val callId = message.optString("toolCallId")
        if (callId.isBlank()) continue
        val content = message.optJSONArray("content") ?: continue
        val text = buildString {
            for (i in 0 until content.length()) {
                val part = content.optJSONObject(i) ?: continue
                val chunk = compactText(part.optString("text", ""))
                if (chunk.isNotEmpty()) {
                    if (isNotEmpty()) append(' ')
                    append(chunk)
                }
            }
        }
        if (text.isNotBlank()) results[callId] = text
    }

    val entries = mutableListOf<TrajectoryEntry>()
    for (record in sorted) {
        when (record.type) {
            "assistant/message" -> {
                val message = record.data.optJSONObject("message") ?: continue
                val content = message.optJSONArray("content") ?: continue
                for (i in 0 until content.length()) {
                    val part = content.optJSONObject(i) ?: continue
                    if (part.optString("type") != "reasoning") continue
                    val text = compactText(part.optString("text", ""))
                    if (text.isNotEmpty()) {
                        entries += TrajectoryEntry("r-${record.seq}-$i", TrajectoryKind.Reasoning, text, text)
                    }
                }
            }
            "tool/call" -> {
                val name = record.data.optString("name", "tool")
                val arguments = compactText(record.data.optString("arguments", ""))
                val callId = record.data.optString("callId")
                var text = if (arguments.isBlank()) name else "$name $arguments"
                val result = results[callId]
                if (!result.isNullOrBlank()) text += " → ${result.take(160)}"
                val rawArguments = record.data.optString("arguments", "")
                val prettyArguments = runCatching { org.json.JSONObject(rawArguments).toString(2) }
                    .getOrDefault(rawArguments)
                    .ifBlank { "(无)" }
                val detail = buildString {
                    appendLine("工具：$name")
                    if (callId.isNotBlank()) appendLine("Call ID：$callId")
                    appendLine()
                    appendLine("参数：")
                    appendLine(prettyArguments)
                    appendLine()
                    append("结果：")
                    if (result.isNullOrBlank()) append("(暂无结果)") else append("\n").append(result)
                }
                entries += TrajectoryEntry("t-${record.seq}", TrajectoryKind.Tool, text, detail)
            }
        }
    }
    return entries
}

/**
 * A first trajectory view built from the real Session event stream: every
 * assistant reasoning block and every tool call becomes a row. Search filters
 * the rows locally. The step chart from the web is not reproduced yet.
 */
@Composable
fun TrajectoryContent(state: ChatUiState, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    var toolsOnly by remember { mutableStateOf(false) }
    var detailEntry by remember(state.selectedSessionId) { mutableStateOf<TrajectoryEntry?>(null) }
    var entries by remember(state.selectedSessionId) { mutableStateOf<List<TrajectoryEntry>?>(null) }
    LaunchedEffect(state.historyRecords, state.selectedSessionId) {
        val started = SystemClock.elapsedRealtime()
        val built = withContext(Dispatchers.Default) { buildTrajectoryEntries(state.historyRecords) }
        entries = built
        Log.i("DshTrajectory", "trajectory rows=${built.size} in ${SystemClock.elapsedRealtime() - started}ms")
    }
    val allEntries = entries
    val shown = remember(allEntries, query, toolsOnly) {
        val base = if (toolsOnly) allEntries.orEmpty().filter { it.kind == TrajectoryKind.Tool } else allEntries.orEmpty()
        if (query.isBlank()) base else base.filter { it.text.contains(query, ignoreCase = true) }
    }
    val bottomInset = if (state.goalObjective != null || state.sessions.isEmpty()) 176.dp else 132.dp
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = bottomInset),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            TrajectoryFilterLabel("时长")
            TrajectoryFilterLabel("轮次")
            TrajectoryFilterLabel("调用")
            TrajectoryFilterLabel("子调用")
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                            .toggleable(value = toolsOnly, role = Role.Checkbox) { toolsOnly = it }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "仅工具调用",
                    color = if (toolsOnly) DshColors.accent else DshColors.labelTertiary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(170.dp)
                    .height(32.dp)
                    .border(1.dp, DshColors.borderL3, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(DshIcons.searchOutlineRegular, contentDescription = null, tint = DshColors.labelSecondary, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text("搜索", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp),
                            cursorBrush = SolidColor(DshColors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (allEntries == null) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("正在加载轨迹…", color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
            }
        } else if (shown.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    if (query.isNotBlank() || toolsOnly) "没有匹配的轨迹" else "暂无轨迹",
                    color = DshColors.labelTertiary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                items(shown, key = { it.id }) { entry ->
                    TrajectoryRow(entry) { detailEntry = entry }
                }
            }
        }
    }
    val detail = detailEntry
    if (detail != null) {
        TrajectoryDetailDialog(detail) { detailEntry = null }
    }
}

@Composable
private fun TrajectoryFilterLabel(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = DshColors.labelTertiary, fontSize = 13.sp, lineHeight = 20.sp)
        Spacer(Modifier.width(2.dp))
        Icon(
            DshIcons.chevronDownOutlineRegular,
            contentDescription = null,
            tint = DshColors.labelTertiary,
            modifier = Modifier.size(12.dp),
        )
    }
}

@Composable
private fun TrajectoryRow(entry: TrajectoryEntry, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (entry.kind) {
            TrajectoryKind.Reasoning -> Icon(
                DshIcons.sparkleRegular,
                contentDescription = "推理",
                tint = DshColors.accent,
                modifier = Modifier.size(15.dp),
            )
            TrajectoryKind.Tool -> Icon(
                Icons.Outlined.Build,
                contentDescription = "工具调用",
                tint = Color(0xFFE6A23C),
                modifier = Modifier.size(15.dp),
            )
        }
        Spacer(Modifier.width(9.dp))
        Text(
            entry.text,
            color = DshColors.labelSecondary,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TrajectoryDetailDialog(entry: TrajectoryEntry, onDismiss: () -> Unit) {
    val isTool = entry.kind == TrajectoryKind.Tool
    val scroll = rememberScrollState()
    val clipboard = LocalClipboardManager.current
    var copied by remember(entry.id) { mutableStateOf(false) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DshColors.bgLayer1)
                .border(0.5.dp, DshColors.borderL3, RoundedCornerShape(18.dp))
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (isTool) Icons.Outlined.Build else DshIcons.sparkleRegular,
                    contentDescription = null,
                    tint = if (isTool) Color(0xFFE6A23C) else DshColors.accent,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (isTool) "工具调用详情" else "推理详情",
                    color = DshColors.labelPrimary,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                )
                val detailTypeLabel = if (isTool) toolTypeLabel(entry.text.substringBefore(' ')) else null
                if (detailTypeLabel != null) {
                    Spacer(Modifier.width(5.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(DshColors.bgLayer3)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(detailTypeLabel, color = DshColors.labelSecondary, fontSize = 9.sp, lineHeight = 12.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) {
                                clipboard.setText(AnnotatedString(entry.detail))
                            copied = true
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (copied) "已复制" else "复制",
                        color = if (copied) DshColors.accent else DshColors.labelSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onDismiss)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("关闭", color = DshColors.labelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                if (isTool && looksLikeDiff(entry.detail)) diffHighlighted(entry.detail) else AnnotatedString(entry.detail),
                color = DshColors.labelSecondary,
                fontSize = if (isTool) 12.sp else 13.sp,
                lineHeight = if (isTool) 18.sp else 20.sp,
                modifier = Modifier.verticalScroll(scroll),
            )
        }
    }
}
