package com.bksd.mono.water.water

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import kotlin.math.PI

private const val TURN_MILLIS = 30_000
private const val FULL_TURN = 360f
private const val START_DEGREES = -90f

@Composable
fun HintRing(
    text: String,
    turning: Boolean,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val style = Tokens.typography.labelSmall.copy(color = Tokens.colors.onBackground)
    val glyphs =
        remember(text, style, measurer) {
            text.map { character -> measurer.measure(character.toString(), style) }
        }
    val rotation = hintRotation(turning = turning && !Tokens.reduceMotion)
    Canvas(
        modifier =
            modifier
                .clearAndSetSemantics {}
                .graphicsLayer { rotationZ = rotation.value },
    ) {
        val radius = MonoWaterDimens.hintRadius.toPx()
        val circumference = (2 * PI * radius).toFloat()
        val centres = circularAdvances(glyphs.map { it.size.width.toFloat() }, circumference)
        glyphs.forEachIndexed { index, glyph ->
            val degrees = START_DEGREES + centres[index] / circumference * FULL_TURN
            rotate(degrees = degrees, pivot = center) {
                drawText(
                    textLayoutResult = glyph,
                    topLeft = Offset(center.x - glyph.size.width / 2f, center.y - radius - glyph.firstBaseline),
                )
            }
        }
    }
}

@Composable
private fun hintRotation(turning: Boolean): State<Float> {
    if (!turning) return remember { mutableFloatStateOf(0f) }
    val transition = rememberInfiniteTransition()
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = FULL_TURN,
        animationSpec =
            infiniteRepeatable(
                animation = tween(TURN_MILLIS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
    )
}

@Preview
@Composable
private fun HintRingPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        HintRing(
            text = "TAP TO ADD · SWIPE TO ADJUST · HOLD TO POUR ·",
            turning = false,
            modifier = Modifier.size(MonoWaterDimens.orbSize),
        )
    }
}
