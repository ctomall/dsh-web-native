package dev.dsh.webnative.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.dsh.webnative.ui.theme.DshColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Branded cold-open animation. It sits above ChatScreen while the real host
 * session list/history loads, then fades away to reveal the actual chat (never
 * the frozen SampleChat fixture).
 */
@Composable
fun DshStartupOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.74f) }
    val progress = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val pulseTransition = rememberInfiniteTransition(label = "dsh-startup-pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1450, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dsh-startup-pulse-value",
    )

    LaunchedEffect(Unit) {
        coroutineScope {
            launch { contentAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
            launch {
                logoScale.animateTo(
                    1f,
                    tween(780, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                )
            }
        }
        progress.animateTo(
            1f,
            tween(
                durationMillis = 1120,
                delayMillis = 90,
                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
            ),
        )
        delay(160)
        exitAlpha.animateTo(0f, tween(320, easing = FastOutLinearInEasing))
        onFinished()
    }

    Box(
        modifier
            .fillMaxSize()
            .background(DshColors.bgBase)
            .semantics { contentDescription = "DSH 启动动画" }
            .graphicsLayer { alpha = exitAlpha.value },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.43f)
            val glow = Brush.radialGradient(
                colors = listOf(
                    DshColors.accent.copy(alpha = 0.12f),
                    DshColors.accent.copy(alpha = 0.035f),
                    Color.Transparent,
                ),
                center = center,
                radius = size.minDimension * 0.62f,
            )
            drawCircle(brush = glow, radius = size.minDimension * 0.62f, center = center)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(156.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val minSide = size.minDimension
                    val fade = 1f - pulse
                    drawCircle(
                        color = DshColors.accent.copy(alpha = 0.10f + 0.18f * fade),
                        radius = minSide * (0.34f + 0.16f * pulse),
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                    drawCircle(
                        color = DshColors.accent.copy(alpha = 0.10f * fade),
                        radius = minSide * (0.26f + 0.22f * pulse),
                        center = center,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                Box(
                    Modifier
                        .size(88.dp)
                        .graphicsLayer {
                            alpha = contentAlpha.value
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF7AAAFF),
                                    Color(0xFF4D7AE6),
                                    Color(0xFF355CCB),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "DSH",
                        color = Color.White,
                        fontSize = 27.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Column(
                modifier = Modifier.graphicsLayer { alpha = contentAlpha.value },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "DeepSeek Harness",
                    color = DshColors.labelPrimary,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "正在恢复工作区",
                    color = DshColors.labelTertiary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            }
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier
                    .width(132.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(DshColors.accent.copy(alpha = 0.16f)),
            ) {
                Box(
                    Modifier
                        .width((132f * progress.value).coerceAtLeast(3f).dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(DshColors.accent),
                )
            }
        }
    }
}
