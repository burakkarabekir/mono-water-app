package com.bksd.mono.water.water

import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens

private val FocusRingWidth = 2.dp

fun Modifier.focusRing(shape: Shape): Modifier =
    composed {
        var focused by remember { mutableStateOf(false) }
        val color = Tokens.colors.accent
        onFocusChanged { focused = it.isFocused }
            .then(if (focused) Modifier.border(FocusRingWidth, color, shape) else Modifier)
    }

fun Modifier.keyActivation(onActivate: () -> Unit): Modifier =
    onKeyEvent { event ->
        val activates = event.key == Key.Enter || event.key == Key.Spacebar || event.key == Key.NumPadEnter
        if (activates && event.type == KeyEventType.KeyUp) onActivate()
        activates
    }.focusable()
