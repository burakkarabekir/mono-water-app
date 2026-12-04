package com.bksd.mono.water.water

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.domain.SCALE_LONG_TICK_ML
import com.bksd.mono.water.domain.SCALE_SPAN_ML
import com.bksd.mono.water.domain.SCALE_TICK_ML
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import kotlin.math.abs

const val SCALE_FADE_MILLIS = 300
private const val TICK_ALPHA = 0.4f
private const val TICK_END_X = 208f
private const val LONG_TICK = 20f
private const val SHORT_TICK = 12f
private const val TICK_THICKNESS = 1.5f
private const val ZERO_Y = 488f
private const val SPAN_Y = 324f
private const val LABEL_END_X = 183f
private const val MARKER_LINE_X = 212f
private const val MARKER_LINE_LENGTH = 14f
private const val MARKER_LINE_THICKNESS = 2f
private const val MARKER_TEXT_X = 230f
private const val MARKER_TEXT_INSIDE_END_X = 184f
private const val MARKER_DAMPING = 0.65f
private const val MARKER_STIFFNESS = 300f

@Composable
fun TotalScale(
    visible: Boolean,
    fraction: Float,
    totalText: String,
    lowerLabel: String,
    upperLabel: String,
    unit: Float,
    roomEnd: Dp,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = Tokens.reduceMotion
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(SCALE_FADE_MILLIS, easing = LinearOutSlowInEasing),
    )
    val shownFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = if (reduceMotion) snap() else spring(MARKER_DAMPING, MARKER_STIFFNESS),
    )
    val measurer = rememberTextMeasurer()
    val tickColor = Tokens.colors.onSurface.copy(alpha = TICK_ALPHA)
    val markerColor = Tokens.colors.accent
    val labelStyle =
        Tokens.typography.labelSmall.copy(
            fontWeight = FontWeight.Medium,
            lineHeight = 12.sp,
            color = Tokens.colors.onSurfaceVariant,
        )
    val markerStyle =
        Tokens.typography.titleMedium.copy(
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = Tokens.colors.onSurface,
        )
    Canvas(modifier = modifier) {
        if (alpha <= 0f) return@Canvas
        val px = unit * density
        val markerY = (ZERO_Y - SPAN_Y * shownFraction) * px
        val marker = measurer.measure(totalText, markerStyle, maxLines = 1)
        val fitsOutside = MARKER_TEXT_X * px + marker.size.width <= size.width + roomEnd.toPx()
        val markerLeft =
            if (fitsOutside) MARKER_TEXT_X * px else MARKER_TEXT_INSIDE_END_X * px - marker.size.width
        drawTicks(px, tickColor, alpha)
        listOf(lowerLabel to 0.5f, upperLabel to 1f).forEach { (text, at) ->
            val label = measurer.measure(text, labelStyle, maxLines = 1)
            val labelY = (ZERO_Y - SPAN_Y * at) * px
            val covered = !fitsOutside && abs(labelY - markerY) < (label.size.height + marker.size.height) / 2f
            if (!covered) drawCentred(label, LABEL_END_X * px - label.size.width, labelY, alpha)
        }
        val lineHeight = MARKER_LINE_THICKNESS.dp.toPx()
        drawRoundRect(
            color = markerColor,
            topLeft = Offset(MARKER_LINE_X * px, markerY - lineHeight / 2),
            size = Size(MARKER_LINE_LENGTH * px, lineHeight),
            cornerRadius = CornerRadius(lineHeight / 2),
            alpha = alpha,
        )
        drawCentred(marker, markerLeft, markerY, alpha)
    }
}

private fun DrawScope.drawTicks(
    px: Float,
    color: Color,
    alpha: Float,
) {
    val thickness = (TICK_THICKNESS * px).coerceAtLeast(1f)
    for (ml in SCALE_TICK_ML..SCALE_SPAN_ML step SCALE_TICK_ML) {
        val length = (if (ml % SCALE_LONG_TICK_ML == 0) LONG_TICK else SHORT_TICK) * px
        val y = (ZERO_Y - SPAN_Y * ml / SCALE_SPAN_ML) * px
        drawRoundRect(
            color = color,
            topLeft = Offset(TICK_END_X * px - length, y - thickness / 2),
            size = Size(length, thickness),
            cornerRadius = CornerRadius(thickness / 2),
            alpha = alpha,
        )
    }
}

private fun DrawScope.drawCentred(
    text: TextLayoutResult,
    left: Float,
    centreY: Float,
    alpha: Float,
) {
    drawText(text, topLeft = Offset(left, centreY - text.size.height / 2f), alpha = alpha)
}

@Preview
@Composable
private fun TotalScalePreview() {
    ProvideMonoWaterTheme(useDark = false) {
        Box(modifier = Modifier.size(390.dp, 520.dp).background(Tokens.colors.background)) {
            TotalScale(
                visible = true,
                fraction = 0.625f,
                totalText = "1,250 ml",
                lowerLabel = "1 L",
                upperLabel = "2 L",
                unit = 1f,
                roomEnd = 77.dp,
                modifier =
                    Modifier
                        .offset(x = 85.dp, y = 10.dp)
                        .size(MonoWaterDimens.bottleWidth, MonoWaterDimens.bottleHeight),
            )
        }
    }
}
