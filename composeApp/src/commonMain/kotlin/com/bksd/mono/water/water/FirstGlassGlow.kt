package com.bksd.mono.water.water

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

const val GLOW_IN_MILLIS = 200
const val GLOW_HOLD_MILLIS = 1_000L
const val GLOW_OUT_MILLIS = 600

@Composable
fun rememberGlowAlpha(
    token: Int,
    peak: Boolean = false,
): () -> Float {
    val alpha = remember { Animatable(if (peak) 1f else 0f) }
    var seen by remember { mutableIntStateOf(token) }
    LaunchedEffect(token) {
        if (token != seen) {
            seen = token
            alpha.animateTo(1f, tween(GLOW_IN_MILLIS))
            delay(GLOW_HOLD_MILLIS.milliseconds)
            alpha.animateTo(0f, tween(GLOW_OUT_MILLIS))
        }
    }
    return { alpha.value }
}

fun Modifier.firstGlassGlow(
    alpha: () -> Float,
    halo: Color,
    haloWidth: Dp,
    glow: Color,
    glowBlur: Dp,
    glowSpread: Dp,
): Modifier =
    drawBehind {
        val strength = alpha()
        if (strength <= 0f) return@drawBehind
        val radius = size.minDimension / 2
        val outline = Path().apply { addOval(Rect(Offset.Zero, size)) }
        clipPath(path = outline, clipOp = ClipOp.Difference) {
            val solid = radius + glowSpread.toPx()
            val outer = solid + glowBlur.toPx()
            drawCircle(
                brush =
                    Brush.radialGradient(
                        0f to glow.copy(alpha = glow.alpha * strength),
                        solid / outer to glow.copy(alpha = glow.alpha * strength),
                        1f to Color.Transparent,
                        center = center,
                        radius = outer,
                    ),
                radius = outer,
                center = center,
            )
            drawCircle(
                color = halo.copy(alpha = halo.alpha * strength),
                radius = radius + haloWidth.toPx() / 2,
                center = center,
                style = Stroke(haloWidth.toPx()),
            )
        }
    }
