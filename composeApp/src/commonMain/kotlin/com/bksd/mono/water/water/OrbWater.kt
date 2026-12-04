package com.bksd.mono.water.water

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.theme.LocalMonoWaterColors
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme

const val ORB_LEVEL_MILLIS = 700
const val ORB_POUR_LEVEL_MILLIS = 120
const val ORB_SLOSH_MILLIS = 1_400
const val ORB_ROCK_MILLIS = 2_200
private const val ROCK_DEGREES = 2.5f
val WaterLevelEasing = CubicBezierEasing(0.25f, 0.9f, 0.3f, 1f)

@Composable
fun OrbWater(
    fraction: Float,
    pouring: Boolean,
    rocking: Boolean,
    sloshToken: Int,
    fullHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = LocalMonoWaterColors.current
    val reduceMotion = Tokens.reduceMotion
    val level by animateFloatAsState(
        targetValue = fraction,
        animationSpec =
            if (pouring) {
                tween(ORB_POUR_LEVEL_MILLIS, easing = LinearEasing)
            } else {
                tween(ORB_LEVEL_MILLIS, easing = WaterLevelEasing)
            },
    )
    val waves = rememberWavePhases(moving = !reduceMotion)
    val angle = remember { Animatable(0f) }
    var sloshed by remember { mutableIntStateOf(sloshToken) }
    LaunchedEffect(rocking, sloshToken, reduceMotion) {
        when {
            reduceMotion -> {
                sloshed = sloshToken
                angle.snapTo(0f)
            }

            rocking -> {
                sloshed = sloshToken
                angle.snapTo(0f)
                angle.animateTo(
                    targetValue = 0f,
                    animationSpec =
                        infiniteRepeatable(
                            keyframes {
                                durationMillis = ORB_ROCK_MILLIS
                                0f at 0 using EaseInOut
                                -ROCK_DEGREES at ORB_ROCK_MILLIS / 4 using EaseInOut
                                ROCK_DEGREES at ORB_ROCK_MILLIS * 3 / 4 using EaseInOut
                                0f at ORB_ROCK_MILLIS
                            },
                            RepeatMode.Restart,
                        ),
                )
            }

            sloshed != sloshToken -> {
                sloshed = sloshToken
                angle.snapTo(0f)
                angle.animateTo(
                    targetValue = 0f,
                    animationSpec =
                        keyframes {
                            durationMillis = ORB_SLOSH_MILLIS
                            0f at 0 using EaseInOut
                            -5f at ORB_SLOSH_MILLIS * 18 / 100 using EaseInOut
                            3.5f at ORB_SLOSH_MILLIS * 42 / 100 using EaseInOut
                            -1.8f at ORB_SLOSH_MILLIS * 66 / 100 using EaseInOut
                            0.8f at ORB_SLOSH_MILLIS * 84 / 100 using EaseInOut
                            0f at ORB_SLOSH_MILLIS
                        },
                )
            }

            else -> {
                angle.snapTo(0f)
            }
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        if (level <= 0f) return@Canvas
        val surfaceY = size.height - fullHeight.toPx() * level
        rotate(degrees = angle.value, pivot = Offset(size.width / 2, surfaceY)) {
            val bounds = orbWaterBounds(surfaceY, density)
            drawWavyWater(
                bounds = bounds,
                unit = density,
                frontPhase = waves.front,
                backPhase = waves.back,
                body =
                    Brush.verticalGradient(
                        listOf(colors.orbWaterTop, colors.orbWaterBottom),
                        startY = bounds.surfaceY,
                        endY = bounds.floor,
                    ),
                wave = colors.orbWaterTop,
                edge = colors.orbWaterEdge,
            )
        }
    }
}

@Preview
@Composable
private fun OrbWaterPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        Box(modifier = Modifier.size(MonoWaterDimens.orbInnerSize)) {
            OrbWater(
                fraction = 0.5f,
                pouring = false,
                rocking = false,
                sloshToken = 0,
                fullHeight = MonoWaterDimens.orbWaterFullHeight,
            )
        }
    }
}
