package dev.dsh.webnative.update

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.dsh.webnative.BuildConfig
import dev.dsh.webnative.ui.theme.DshColors
import java.util.Locale

@Composable
fun UpdateDialog(
    state: UpdateUiState,
    onUpgrade: (UpdateRelease) -> Unit,
    onRetryInstall: () -> Unit,
    onRetryCheck: () -> Unit,
    onDismiss: () -> Unit,
) {
    when (state) {
        UpdateUiState.Idle, UpdateUiState.Checking, UpdateUiState.UpToDate -> Unit
        is UpdateUiState.Available -> UpdateAlert(
            title = "发现新版本 v${state.release.versionName}",
            body = buildString {
                if (state.release.notes.isNotBlank()) append(state.release.notes.trim())
                else append("新版本已发布，建议升级。")
                append("\n\n当前 v${BuildConfig.VERSION_NAME} → v${state.release.versionName}")
                append(" · ${formatBytes(state.release.sizeBytes)}")
            },
            confirmText = "一键升级",
            onConfirm = { onUpgrade(state.release) },
            dismissText = "稍后",
            onDismiss = onDismiss,
        )

        is UpdateUiState.Downloading -> {
            val total = if (state.total > 0) state.total else state.release.sizeBytes
            val fraction = if (total > 0) (state.downloaded.toFloat() / total).coerceIn(0f, 1f) else 0f
            AlertDialog(
                onDismissRequest = {},
                containerColor = DshColors.bgLayer1,
                titleContentColor = DshColors.labelPrimary,
                textContentColor = DshColors.labelSecondary,
                title = { Text("正在下载 v${state.release.versionName}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
                text = {
                    Column {
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxWidth(),
                            color = DshColors.accent,
                            trackColor = DshColors.bgLayer3,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "${(fraction * 100).toInt()}% · ${formatBytes(state.downloaded)} / ${formatBytes(total)}",
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {}, enabled = false) { Text("下载中…") }
                },
            )
        }

        is UpdateUiState.Ready -> UpdateAlert(
            title = "安装器已打开",
            body = "已启动 Android 系统安装器来安装 v${state.release.versionName}。请按系统提示确认；若安装器被关闭，可再次打开。",
            confirmText = "再次打开安装器",
            onConfirm = onRetryInstall,
            dismissText = "关闭",
            onDismiss = onDismiss,
        )

        is UpdateUiState.NeedsPermission -> UpdateAlert(
            title = "需要允许安装应用",
            body = "请在系统设置中允许 DSH Web Native 安装未知应用（仅此来源），返回后点击“继续安装”。",
            confirmText = "继续安装",
            onConfirm = onRetryInstall,
            dismissText = "关闭",
            onDismiss = onDismiss,
        )

        is UpdateUiState.Failed -> UpdateAlert(
            title = "更新失败",
            body = state.message,
            confirmText = "重试",
            onConfirm = { if (state.release != null) onUpgrade(state.release) else onRetryCheck() },
            dismissText = "关闭",
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun UpdateAlert(
    title: String,
    body: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String? = null,
    onDismiss: () -> Unit = {},
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DshColors.bgLayer1,
        titleContentColor = DshColors.labelPrimary,
        textContentColor = DshColors.labelSecondary,
        title = { Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
        text = { Text(body, fontSize = 13.sp, lineHeight = 20.sp) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = DshColors.accent, contentColor = Color.White),
            ) { Text(confirmText) }
        },
        dismissButton = dismissText?.let {
            {
                TextButton(onClick = onDismiss) { Text(dismissText, color = DshColors.labelSecondary) }
            }
        },
    )
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.0f KB", kb)
    return String.format(Locale.US, "%.1f MB", kb / 1024.0)
}
