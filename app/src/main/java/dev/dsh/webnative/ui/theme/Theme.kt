package dev.dsh.webnative.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** Shared `ui-theme.preference`: system / light / dark. */
object DshThemePreference {
    var preference: String by mutableStateOf("system")
    var terminalFontSize: Int by mutableStateOf(13)
    var codeFontSize: Int by mutableStateOf(11)
}

/**
 * DSH design tokens. Dark values come from body[data-ds-dark-theme]; light
 * values from the same design-platform.css root palette. Getters read a
 * snapshot state so changing ui-theme.preference recomposes the UI.
 */
object DshColors {
    private var lightMode by mutableStateOf(false)

    internal fun setLightMode(light: Boolean) {
        lightMode = light
    }

    private fun pick(dark: Color, light: Color): Color = if (lightMode) light else dark

    val bgBase get() = pick(Color(0xFF151517), Color(0xFFFFFFFF))
    val bgLayer1 get() = pick(Color(0xFF232324), Color(0xFFFFFFFF))
    val bgLayer2 get() = pick(Color(0xFF2C2C2E), Color(0xFFFFFFFF))
    val bgLayer3 get() = pick(Color(0xFF353638), Color(0xFFFFFFFF))
    val labelPrimary get() = pick(Color(0xFFF9FAFB), Color(0xFF0F1115))
    val labelPrimaryDimmed get() = pick(Color(0xFFEBEEF2), Color(0xFF151517))
    val labelSecondary get() = pick(Color(0xFFCFD3D6), Color(0xFF61666B))
    val labelTertiary get() = pick(Color(0xFFADB2B8), Color(0xFF81858C))
    val labelCaption get() = pick(Color(0xFF81858C), Color(0xFFADB2B8))
    val accent get() = pick(Color(0xFF7AAAFF), Color(0xFF4176E6))
    val error get() = pick(Color(0xFFF25A5A), Color(0xFFEC1313))
    val bubble get() = pick(Color(0xFF2C2C2E), Color(0xFFEDF3FE))
    val inputMajor get() = pick(Color(0xFF2C2C2E), Color(0xFFFFFFFF))
    val interactiveHover get() =
        if (lightMode) Color(0.149f, 0.192f, 0.282f, 0.06f) else Color.White.copy(alpha = 0.08f)
    val interactiveActive get() =
        if (lightMode) Color(0.149f, 0.192f, 0.282f, 0.10f) else Color.White.copy(alpha = 0.14f)
    val borderL1 get() = if (lightMode) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f)
    val borderL2 get() = if (lightMode) Color.Black.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.12f)
    val borderL3 get() = if (lightMode) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.16f)
    val menuSurface get() =
        if (lightMode) Color(0.988f, 0.992f, 0.996f, 0.70f) else Color(0.188f, 0.192f, 0.212f, 0.64f)
    val menuOpaque get() = pick(Color(0xFF26262B), Color(0xFFFCFDFE))
    val buttonPrimaryFill get() = pick(Color(0xFFF9FAFB), Color(0xFF0F1115))
    val buttonPrimaryText get() = pick(Color(0xFF0F1115), Color(0xFFFFFFFF))
    val selectedControl get() = pick(Color(0xFF43454A), Color(0xFFE9ECF2))
    val sidebarBackground get() = pick(Color(0xFF1B1B1C), Color(0xFFF9FAFB))
    val newSessionFill get() = pick(Color(0xFF43454A), Color(0xFFE4EAF4))
    val switchThumb get() = pick(Color(0xFFCFD3D6), Color(0xFFFFFFFF))
}

@Composable
fun DshTheme(content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (DshThemePreference.preference) {
        "light" -> false
        "dark" -> true
        else -> systemDark
    }
    DshColors.setLightMode(!dark)
    val scheme = darkColorScheme(
        background = DshColors.bgBase,
        surface = DshColors.bgLayer2,
        onBackground = DshColors.labelPrimary,
        onSurface = DshColors.labelPrimary,
        onSurfaceVariant = DshColors.labelSecondary,
        primary = DshColors.accent,
        onPrimary = Color.White,
        outline = DshColors.borderL2,
        error = DshColors.error,
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
