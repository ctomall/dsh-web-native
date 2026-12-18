package dev.dsh.webnative.ui.plugins

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/**
 * The DSH mobile plugin page measured at 390×844
 * (`docs/reference/measurements/plugins-metrics.json`).
 */
@Composable
fun PluginsContent(state: ChatUiState, onStateChange: (ChatUiState) -> Unit) {
    var switches by remember { mutableStateOf(setOf("自动电脑操作")) }
    Box(Modifier.fillMaxSize().background(DshColors.bgBase)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 48.dp),
        ) {
            Spacer(Modifier.height(48.dp))
            PluginsHeader()
            Spacer(Modifier.height(32.dp))
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                PluginSection(
                    title = "内置插件配置",
                    items = BUILTIN_PLUGINS,
                    switches = switches,
                    onToggle = { title ->
                        switches = if (title in switches) switches - title else switches + title
                    },
                )
                PluginSection(
                    title = "实验性插件",
                    items = EXPERIMENTAL_PLUGINS,
                    switches = switches,
                    onToggle = { title ->
                        switches = if (title in switches) switches - title else switches + title
                    },
                    showMore = true,
                )
            }
        }
        SidebarOpener(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 11.dp),
            onClick = { onStateChange(state.toggleSidebar()) },
        )
    }
}

@Composable
private fun PluginsHeader() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(80.dp)) {
        Column(Modifier.align(Alignment.TopStart).padding(top = 28.dp)) {
            Text("插件", color = DshColors.labelPrimary, fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("安装、启用和配置插件", color = DshColors.labelSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(20.dp).clip(RoundedCornerShape(8.dp)).clickable {}, contentAlignment = Alignment.Center) {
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
                    .clickable {},
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = "刷新", tint = DshColors.labelPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(16.dp))
            Row(
                modifier = Modifier.height(32.dp).clip(RoundedCornerShape(12.dp)).background(DshColors.buttonPrimaryFill),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(32.dp).clickable {}, contentAlignment = Alignment.Center) {
                    Icon(
                        DshIcons.plusOutlineMedium,
                        contentDescription = "添加插件",
                        tint = Color(0xFF0F1115),
                        modifier = Modifier.size(16.dp),
                    )
                }
                Box(modifier = Modifier.width(0.5.dp).height(32.dp).background(Color.Black.copy(alpha = 0.14f)))
                Box(modifier = Modifier.size(32.dp).clickable {}, contentAlignment = Alignment.Center) {
                    Icon(
                        DshIcons.chevronDownOutlineRegular,
                        contentDescription = "选择添加插件方式",
                        tint = Color(0xFF0F1115),
                        modifier = Modifier.size(16.dp),
                    )
                }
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
                        .clickable {}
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
                    .background(if (isOn) DshColors.buttonPrimaryFill else Color.White.copy(alpha = 0.16f))
                    .clickable(onClick = onToggle),
                contentAlignment = if (isOn) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .padding(2.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (isOn) Color(0xFF0F1115) else Color(0xFFCFD3D6)),
                )
            }
        } else {
            Spacer(Modifier.width(14.dp))
        }
    }
}
