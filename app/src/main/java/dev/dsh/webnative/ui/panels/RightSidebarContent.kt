package dev.dsh.webnative.ui.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloseFullscreen
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.dsh.webnative.ui.chat.ChatUiState
import dev.dsh.webnative.ui.icons.DshIcons
import dev.dsh.webnative.ui.theme.DshColors

private val RightCardBackground = Color(0xFF232324)
private val RightCardBorder = Color.White.copy(alpha = 0.16f)
private val ToolOrange = Color(0xFFE6A23C)

/**
 * Full-screen mobile right-sidebar start panel, measured from the live web
 * (`right-sidebar-metrics.json`): 开始 header, compass, 工作区文件 / 新建终端 /
 * 更多工具 entry cards. The deeper file browser / terminal views are not built yet.
 */
@Composable
fun RightSidebarContent(state: ChatUiState, onStateChange: (ChatUiState) -> Unit) {
    var moreToolsOpen by remember { mutableStateOf(false) }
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
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(216.dp))
                Icon(
                    Icons.Outlined.Explore,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.size(46.dp),
                )
                Spacer(Modifier.height(30.dp))
                RightToolCard(
                    title = "工作区文件",
                    subtitle = "浏览会话工作区的文件",
                    icon = Icons.Outlined.Folder,
                    tint = ToolOrange,
                    height = 68.dp,
                ) { moreToolsOpen = false }
                Spacer(Modifier.height(15.dp))
                RightToolCard(
                    title = "新建终端",
                    subtitle = "在会话工作区运行命令",
                    icon = DshIcons.terminalOutlineRegular,
                    tint = DshColors.accent,
                    height = 66.dp,
                    trailingChevron = true,
                ) { moreToolsOpen = false }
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
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = DshColors.labelPrimary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = DshColors.labelPrimary, fontSize = 13.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun RightTopButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick),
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
            .clickable(onClick = onClick)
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
