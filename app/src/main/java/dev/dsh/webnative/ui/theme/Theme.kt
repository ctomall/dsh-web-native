package dev.dsh.webnative.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Dark-mode alias tokens from the running DSH web UI (0.3.0-rc.4).
 * Source: dsh-client-ui-theme/src/styles/design-platform.css,
 * body[data-ds-dark-theme].
 */
object DshColors {
    val bgBase = Color(0xFF151517)
    val bgLayer1 = Color(0xFF232324)
    val bgLayer2 = Color(0xFF2C2C2E)
    val bgLayer3 = Color(0xFF353638)
    val labelPrimary = Color(0xFFF9FAFB)
    val labelPrimaryDimmed = Color(0xFFEBEEF2)
    val labelSecondary = Color(0xFFCFD3D6)
    val labelTertiary = Color(0xFFADB2B8)
    val labelCaption = Color(0xFF81858C)
    val accent = Color(0xFF7AAAFF)
    val error = Color(0xFFF25A5A)
    val bubble = Color(0xFF2C2C2E)
    val inputMajor = Color(0xFF2C2C2E)
    val interactiveHover = Color.White.copy(alpha = 0.08f)
    val interactiveActive = Color.White.copy(alpha = 0.14f)
    val borderL1 = Color.White.copy(alpha = 0.06f)
    val borderL2 = Color.White.copy(alpha = 0.12f)
    val borderL3 = Color.White.copy(alpha = 0.16f)
    val menuSurface = Color(0.188f, 0.192f, 0.212f, 0.64f) // rgba(48,49,54,.64)
    // Opaque approximation of the web menu surface after backdrop blur (sampled ~rgb(38,38,43)).
    val menuOpaque = Color(0xFF26262B)
    val buttonPrimaryFill = Color(0xFFF9FAFB)
    val buttonPrimaryText = Color(0xFF0F1115)
}

private val DshDarkScheme = darkColorScheme(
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

@Composable
fun DshTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DshDarkScheme, content = content)
}
