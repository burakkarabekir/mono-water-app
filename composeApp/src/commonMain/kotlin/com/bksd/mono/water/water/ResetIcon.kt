package com.bksd.mono.water.water

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme

private const val VIEW = 24f
private const val ARC = "M3 12a9 9 0 1 0 3-6.7L3 8"
private const val CORNER = "M3 3v5h5"

@Composable
fun ResetIcon(modifier: Modifier = Modifier) {
    val color = Tokens.colors.onBackground
    val arc = remember { PathParser().parsePathString(ARC).toPath() }
    val corner = remember { PathParser().parsePathString(CORNER).toPath() }
    Canvas(modifier = modifier.size(28.dp)) {
        val stroke = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(scale = size.width / VIEW, pivot = Offset.Zero) {
            drawPath(path = arc, color = color, style = stroke)
            drawPath(path = corner, color = color, style = stroke)
        }
    }
}

@Preview
@Composable
private fun ResetIconPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        ResetIcon()
    }
}
