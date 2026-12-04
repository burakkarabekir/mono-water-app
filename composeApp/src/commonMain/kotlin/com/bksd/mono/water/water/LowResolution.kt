package com.bksd.mono.water.water

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

private const val BLEED_CELLS = 2

private class FullSize {
    var value = IntSize.Zero
}

@Composable
fun LowResolution(
    factor: Float,
    modifier: Modifier = Modifier,
    bleed: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val full = remember { FullSize() }
    val bleedPx = with(LocalDensity.current) { bleed.toPx() }
    val margin = if (bleed > 0.dp) ceil(bleedPx / factor).toInt() + BLEED_CELLS else 0
    Box(
        modifier =
            modifier.layout { measurable, constraints ->
                val width = constraints.maxWidth
                val height = constraints.maxHeight
                full.value = IntSize(width, height)
                val cellsWide = ceil(width / factor).toInt().coerceAtLeast(1)
                val cellsHigh = ceil(height / factor).toInt().coerceAtLeast(1)
                val stretchX = width.toFloat() / cellsWide
                val stretchY = height.toFloat() / cellsHigh
                val placeable =
                    measurable.measure(Constraints.fixed(cellsWide + margin * 2, cellsHigh + margin * 2))
                layout(width, height) {
                    placeable.placeWithLayer(0, 0) {
                        transformOrigin = TransformOrigin(0f, 0f)
                        scaleX = stretchX
                        scaleY = stretchY
                        translationX = -margin * stretchX
                        translationY = -margin * stretchY
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                }
            },
    ) {
        Box(
            propagateMinConstraints = true,
            modifier =
                Modifier.layout { measurable, constraints ->
                    val size = full.value
                    val cellsWide = constraints.maxWidth - margin * 2
                    val cellsHigh = constraints.maxHeight - margin * 2
                    val placeable = measurable.measure(Constraints.fixed(size.width, size.height))
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.placeWithLayer(0, 0) {
                            transformOrigin = TransformOrigin(0f, 0f)
                            scaleX = cellsWide.toFloat() / size.width
                            scaleY = cellsHigh.toFloat() / size.height
                            translationX = margin.toFloat()
                            translationY = margin.toFloat()
                        }
                    }
                },
        ) {
            content()
        }
    }
}

@Preview
@Composable
private fun LowResolutionPreview() {
    Box(modifier = Modifier.size(120.dp)) {
        LowResolution(factor = 12f, bleed = 8.dp) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2E7FA3), CircleShape))
        }
    }
}
