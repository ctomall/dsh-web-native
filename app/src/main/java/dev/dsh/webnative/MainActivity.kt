package dev.dsh.webnative

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dev.dsh.webnative.data.DshConnectionStore
import dev.dsh.webnative.ui.DshWebNativeApp
import dev.dsh.webnative.ui.theme.DshTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.DEBUG) {
            // Local testing hook until the native "connect DSH" login flow exists:
            // adb shell am start ... --es dsh_base http://127.0.0.1:53999 --es dsh_cookie "..."
            val base = intent?.getStringExtra("dsh_base")
            val cookie = intent?.getStringExtra("dsh_cookie")
            if (!base.isNullOrBlank() && !cookie.isNullOrBlank()) {
                DshConnectionStore.save(this, base, cookie)
            }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            DshTheme {
                DshWebNativeApp()
            }
        }
        if (BuildConfig.DEBUG) hideSystemBarsForScreenshot()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && BuildConfig.DEBUG) hideSystemBarsForScreenshot()
    }

    /**
     * Debug builds are compared against the 390×844 web viewport, which has no
     * Android status/navigation bars. Release builds keep the normal system bars.
     */
    private fun hideSystemBarsForScreenshot() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
