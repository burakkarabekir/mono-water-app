package com.bksd.mono.water.water

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

private const val WAVE_LENGTH = 154f
private const val WAVE_CONTROL = 4f
private const val WAVE_ABOVE_BODY = 3f
private const val WAVE_STROKE = 1.5f
private const val BACK_ALPHA = 0.55f
private const val SIDE_OVERDRAW = 20f
private const val BOTTOM_OVERDRAW = 24f

@Immutable
data class WaterBounds(
    val left: Float,
    val right: Float,
    val surfaceY: Float,
    val floor: Float,
)

fun DrawScope.orbWaterBounds(
    surfaceY: Float,
    unit: Float,
): WaterBounds =
    WaterBounds(
        left = -SIDE_OVERDRAW * unit,
        right = size.width + SIDE_OVERDRAW * unit,
        surfaceY = surfaceY,
        floor = size.height + BOTTOM_OVERDRAW * unit,
    )

fun DrawScope.drawWavyWater(
    bounds: WaterBounds,
    unit: Float,
    frontPhase: Float,
    backPhase: Float,
    body: Brush,
    wave: Color,
    edge: Color,
    amplitude: Float = 1f,
) {
    drawRect(
        brush = body,
        topLeft = Offset(bounds.left, bounds.surfaceY),
        size = Size(bounds.right - bounds.left, bounds.floor - bounds.surfaceY),
    )
    val centre = bounds.surfaceY - WAVE_ABOVE_BODY * unit
    val base = bounds.surfaceY + unit
    val lift = WAVE_CONTROL * unit * amplitude
    val length = WAVE_LENGTH * unit
    val back = wavePath(bounds.left - backPhase * length, bounds.right, centre, base, length, lift, crestFirst = false)
    drawPath(back.filled, color = wave, alpha = BACK_ALPHA)
    val front = wavePath(bounds.left - frontPhase * length, bounds.right, centre, base, length, lift, crestFirst = true)
    drawPath(front.filled, color = wave)
    drawPath(front.line, color = edge, style = Stroke(width = WAVE_STROKE * unit))
}

private class WavePaths(
    val line: Path,
    val filled: Path,
)

private fun wavePath(
    start: Float,
    end: Float,
    centre: Float,
    base: Float,
    length: Float,
    lift: Float,
    crestFirst: Boolean,
): WavePaths {
    val half = length / 2
    val line = Path()
    line.moveTo(start, centre)
    var x = start
    var up = crestFirst
    while (x < end) {
        line.quadraticTo(x + half / 2, if (up) centre - lift else centre + lift, x + half, centre)
        x += half
        up = !up
    }
    val filled = Path()
    filled.addPath(line)
    filled.lineTo(x, base)
    filled.lineTo(start, base)
    filled.close()
    return WavePaths(line, filled)
}
