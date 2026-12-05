package com.bksd.mono.water.water

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.mono.water.theme.LocalMonoWaterColors
import com.bksd.mono.water.theme.ProvideMonoWaterTheme

private const val VIEW = 24f
private const val RING_RADIUS = 9f
private const val STROKE = 2f
private const val DOT_Y = 8f
private const val DOT_RADIUS = 1.25f
private const val STEM_TOP = 11.5f
private const val STEM_BOTTOM = 16.5f

@Composable
fun InfoIcon(
    modifier: Modifier = Modifier,
    color: Color = LocalMonoWaterColors.current.textSecondary,
) {
    Canvas(modifier = modifier.size(20.dp)) {
        val unit = size.width / VIEW
        val center = Offset(size.width / 2, size.height / 2)
        drawCircle(color = color, radius = RING_RADIUS * unit, center = center, style = Stroke(width = STROKE * unit))
        drawCircle(color = color, radius = DOT_RADIUS * unit, center = Offset(center.x, DOT_Y * unit))
        drawLine(
            color = color,
            start = Offset(center.x, STEM_TOP * unit),
            end = Offset(center.x, STEM_BOTTOM * unit),
            strokeWidth = STROKE * unit,
            cap = StrokeCap.Round,
        )
    }
}

@Preview
@Composable
private fun InfoIconPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        InfoIcon()
    }
}
