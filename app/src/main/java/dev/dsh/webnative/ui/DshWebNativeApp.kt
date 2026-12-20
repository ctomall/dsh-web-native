package dev.dsh.webnative.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.dsh.webnative.BuildConfig
import dev.dsh.webnative.ui.chat.ChatScreen
import dev.dsh.webnative.ui.chat.ChatUiState
import dev.dsh.webnative.ui.theme.DshColors
import dev.dsh.webnative.update.UpdateController
import dev.dsh.webnative.update.UpdateDialog

@Composable
fun DshWebNativeApp() {
    val context = LocalContext.current
    val updateController = remember { UpdateController(context) }
    val startupState = remember { ChatUiState.startup() }
    var startupVisible by rememberSaveable { mutableStateOf(true) }

    // Silent startup check: a newer GitHub Release opens the one-tap update dialog.
    LaunchedEffect(Unit) { updateController.check(silent = true) }

    // Debug builds run immersive so screenshots can be compared 1:1 with the
    // 390×844 web viewport. Release builds keep standard Android system bars
    // and avoid drawing the header/composer underneath them.
    Box(Modifier.fillMaxSize().background(DshColors.bgBase)) {
        Box(
            Modifier
                .fillMaxSize()
                .then(if (BuildConfig.DEBUG) Modifier else Modifier.systemBarsPadding())
                .imePadding(),
        ) {
            ChatScreen(initialState = startupState)
        }
        if (startupVisible) {
            DshStartupOverlay(onFinished = { startupVisible = false })
        }
    }
    UpdateDialog(
        state = updateController.state,
        onUpgrade = updateController::upgrade,
        onRetryInstall = updateController::retryInstall,
        onRetryCheck = { updateController.check(silent = false) },
        onDismiss = updateController::dismiss,
    )
}
