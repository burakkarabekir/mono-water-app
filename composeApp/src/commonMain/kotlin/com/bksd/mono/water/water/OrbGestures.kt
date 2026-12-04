package com.bksd.mono.water.water

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput

fun Modifier.orbGestures(onIntent: (WaterIntent) -> Unit): Modifier =
    pointerInput(onIntent) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            onIntent(WaterIntent.Down)
            var finished = false
            try {
                while (!finished) {
                    val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                    when {
                        change == null -> {
                            onIntent(WaterIntent.Cancel)
                            finished = true
                        }

                        change.changedToUp() -> {
                            onIntent(WaterIntent.Up)
                            finished = true
                        }

                        else -> {
                            onIntent(WaterIntent.Move((down.position.y - change.position.y).toDp().value))
                            change.consume()
                        }
                    }
                }
            } finally {
                if (!finished) onIntent(WaterIntent.Cancel)
            }
        }
    }
