package dev.dsh.webnative.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.dsh.webnative.ui.chat.ChatScreen
import dev.dsh.webnative.update.UpdateController
import dev.dsh.webnative.update.UpdateDialog

@Composable
fun DshWebNativeApp() {
    val context = LocalContext.current
    val updateController = remember { UpdateController(context) }

    // Silent startup check: a newer GitHub Release opens the one-tap update dialog.
    LaunchedEffect(Unit) { updateController.check(silent = true) }

    ChatScreen()
    UpdateDialog(
        state = updateController.state,
        onUpgrade = updateController::upgrade,
        onRetryInstall = updateController::retryInstall,
        onRetryCheck = { updateController.check(silent = false) },
        onDismiss = updateController::dismiss,
    )
}
