package com.bksd.mono.water.water

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val CELLS_PER_RADIUS = 1.2f
private const val SMOOTHING = 3f
private val Bleed = 80.dp

@Composable
fun Blurred(
    radius: Dp,
    restRadius: Dp,
    modifier: Modifier = Modifier,
    unbounded: Boolean = false,
    content: @Composable () -> Unit,
) {
    if (LocalNativeBlur.current) {
        val edge = if (unbounded) BlurredEdgeTreatment.Unbounded else BlurredEdgeTreatment.Rectangle
        val bleed = if (unbounded) Bleed else 0.dp
        Box(modifier = modifier.bleedLayer(bleed) { blur(radius, edge) }, propagateMinConstraints = true) { content() }
        return
    }
    val soft = if (restRadius > 0.dp) (radius / restRadius).coerceIn(0f, 1f) else 0f
    val factor = with(LocalDensity.current) { restRadius.toPx() * CELLS_PER_RADIUS }.coerceAtLeast(1f)
    val bleed = if (unbounded) Bleed else 0.dp
    val outer = if (factor > SMOOTHING * 2) SMOOTHING else 1f
    Box(modifier = modifier, propagateMinConstraints = true) {
        Box(modifier = Modifier.fadeLayer(bleed) { 1f - soft }, propagateMinConstraints = true) { content() }
        Box(modifier = Modifier.fadeLayer(bleed) { soft }, propagateMinConstraints = true) {
            LowResolution(factor = outer, bleed = bleed) {
                LowResolution(factor = factor, bleed = bleed) { content() }
            }
        }
    }
}

@Preview
@Composable
private fun BlurredPreview() {
    Box(modifier = Modifier.size(120.dp)) {
        Blurred(radius = 12.dp, restRadius = 12.dp, unbounded = true) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2E7FA3), CircleShape))
        }
    }
}
