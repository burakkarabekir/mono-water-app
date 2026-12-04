package com.bksd.mono.water.water

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

fun Modifier.fadeLayer(
    bleed: Dp,
    alpha: () -> Float,
): Modifier = bleedLayer(bleed) { graphicsLayer { this.alpha = alpha() } }

fun Modifier.bleedLayer(
    bleed: Dp,
    layer: Modifier.() -> Modifier,
): Modifier = resizedBy(bleed).layer().resizedBy(-bleed)

private fun Modifier.resizedBy(amount: Dp): Modifier =
    layout { measurable, constraints ->
        val extra = amount.roundToPx()
        val placeable =
            measurable.measure(Constraints.fixed(constraints.maxWidth + extra * 2, constraints.maxHeight + extra * 2))
        layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(-extra, -extra) }
    }
