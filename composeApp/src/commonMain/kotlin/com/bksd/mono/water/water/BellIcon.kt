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
private const val BODY = "M6 16V11a6 6 0 0 1 12 0v5l1.5 2h-15Z"
private const val CLAPPER = "M10 20.5a2.2 2.2 0 0 0 4 0"

@Composable
fun BellIcon(modifier: Modifier = Modifier) {
    val color = Tokens.colors.onBackground
    val body = remember { PathParser().parsePathString(BODY).toPath() }
    val clapper = remember { PathParser().parsePathString(CLAPPER).toPath() }
    Canvas(modifier = modifier.size(20.dp)) {
        val stroke = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(scale = size.width / VIEW, pivot = Offset.Zero) {
            drawPath(path = body, color = color, style = stroke)
            drawPath(path = clapper, color = color, style = stroke)
        }
    }
}

@Preview
@Composable
private fun BellIconPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        BellIcon()
    }
}
