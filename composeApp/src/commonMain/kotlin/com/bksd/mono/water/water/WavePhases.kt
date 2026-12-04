package com.bksd.mono.water.water

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember

const val WAVE_FRONT_MILLIS = 3_200
const val WAVE_BACK_MILLIS = 4_600

@Stable
class WavePhases(
    private val frontState: State<Float>,
    private val backState: State<Float>,
) {
    val front: Float get() = frontState.value
    val back: Float get() = backState.value
}

@Composable
fun rememberWavePhases(moving: Boolean): WavePhases {
    if (!moving) {
        return remember { WavePhases(mutableFloatStateOf(0f), mutableFloatStateOf(1f)) }
    }
    val transition = rememberInfiniteTransition()
    val front =
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(WAVE_FRONT_MILLIS, easing = LinearEasing)),
        )
    val back =
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(WAVE_BACK_MILLIS, easing = LinearEasing)),
        )
    return remember(front, back) { WavePhases(front, back) }
}
