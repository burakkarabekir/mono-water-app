package com.bksd.mono.water.water

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.theme.LocalMonoWaterColors
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import com.bksd.mono.water.theme.ScenePalette

private const val BOX_WIDTH = 220f
private const val BODY_TOP = 92f
private const val BODY_HEIGHT = 396f
private const val WATER_TOP = 72f
private const val CAP_LEFT = 71f
private const val CAP_WIDTH = 78f
private const val CAP_HEIGHT = 46f

private const val BUBBLE_MILLIS = 1_300f
private const val RIPPLE_MILLIS = 800f
private const val BURST_MILLIS = 1_600
private const val BURST_DONE = 1f
private const val BUBBLE_RISE = 250f
private const val STILL_BUBBLE_DEPTH = 6f

private data class RisingBubble(
    val x: Float,
    val startY: Float,
    val size: Float,
    val delayMillis: Float,
)

private val RisingBubbles =
    listOf(
        RisingBubble(x = 58f, startY = 372f, size = 6f, delayMillis = 0f),
        RisingBubble(x = 92f, startY = 380f, size = 9f, delayMillis = 120f),
        RisingBubble(x = 121f, startY = 368f, size = 5f, delayMillis = 240f),
        RisingBubble(x = 150f, startY = 378f, size = 10f, delayMillis = 60f),
        RisingBubble(x = 176f, startY = 370f, size = 7f, delayMillis = 300f),
    )

private val StillBubbles =
    listOf(
        Rect(176f, 128f, 184f, 138f),
        Rect(188f, 196f, 194f, 203f),
        Rect(170f, 300f, 180f, 312f),
        Rect(150f, 340f, 157f, 349f),
        Rect(186f, 330f, 192f, 337f),
        Rect(52f, 318f, 60f, 328f),
        Rect(70f, 352f, 76f, 359f),
    )

@Composable
fun Bottle(
    capPose: CapPose,
    modifier: Modifier = Modifier,
    burstToken: Int = 0,
    fill: Float = 1f,
    fastFill: Boolean = false,
) {
    val palette = LocalMonoWaterColors.current.scene
    val reduceMotion = Tokens.reduceMotion
    val level by animateFloatAsState(
        targetValue = fill,
        animationSpec =
            if (fastFill) {
                tween(ORB_POUR_LEVEL_MILLIS, easing = LinearEasing)
            } else {
                tween(ORB_LEVEL_MILLIS, easing = WaterLevelEasing)
            },
    )
    val waves = rememberWavePhases(moving = !reduceMotion)
    val burst = remember { Animatable(BURST_DONE) }
    var seenToken by remember { mutableIntStateOf(burstToken) }
    LaunchedEffect(burstToken) {
        if (burstToken != seenToken) {
            seenToken = burstToken
            if (!reduceMotion) {
                burst.snapTo(0f)
                burst.animateTo(BURST_DONE, tween(BURST_MILLIS, easing = LinearEasing))
            }
        }
    }
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val unit = size.width / BOX_WIDTH
            val elapsed = burst.value * BURST_MILLIS
            scale(scale = unit, pivot = Offset.Zero) {
                drawFloorShadow(palette)
                drawMouth(palette)
                drawCollar(palette)
                translate(top = BODY_TOP) { drawBody(palette, elapsed, level, waves.front, waves.back) }
                drawNeckPiece(palette, left = 76f, top = 56f, width = 68f, height = 54f)
            }
        }
        BottleCap(
            pose = capPose,
            modifier =
                Modifier.layout { measurable, constraints ->
                    val unit = constraints.maxWidth / BOX_WIDTH
                    val placeable =
                        measurable.measure(
                            constraints.copy(
                                minWidth = (CAP_WIDTH * unit).toInt(),
                                maxWidth = (CAP_WIDTH * unit).toInt(),
                                minHeight = (CAP_HEIGHT * unit).toInt(),
                                maxHeight = (CAP_HEIGHT * unit).toInt(),
                            ),
                        )
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place((CAP_LEFT * unit).toInt(), 0)
                    }
                },
        )
    }
}

private fun DrawScope.drawNeckPiece(
    palette: ScenePalette,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
) {
    drawRect(
        brush =
            Brush.horizontalGradient(
                0f to palette.neckStops[0],
                0.18f to palette.neckStops[1],
                0.6f to palette.neckStops[2],
                1f to palette.neckStops[3],
                startX = left,
                endX = left + width,
            ),
        topLeft = Offset(left, top),
        size = Size(width, height),
    )
    drawRect(color = palette.glassEdgeLight, topLeft = Offset(left, top), size = Size(1.5f, height))
    drawRect(color = palette.glassEdgeDark, topLeft = Offset(left + width - 1.5f, top), size = Size(1.5f, height))
}

private fun DrawScope.drawMouth(palette: ScenePalette) {
    val left = 81f
    val top = 9f
    val width = 58f
    drawNeckPiece(palette, left = left, top = top, width = width, height = 40f)
    listOf(12f, 21f, 30f).forEach { threadTop ->
        rotate(degrees = -4f, pivot = Offset(left + width / 2, top + threadTop + 1.5f)) {
            drawRoundRect(
                brush =
                    Brush.horizontalGradient(
                        listOf(palette.threadStart, palette.threadEnd),
                        startX = left - 3f,
                        endX = left + width + 3f,
                    ),
                topLeft = Offset(left - 3f, top + threadTop),
                size = Size(width + 6f, 3f),
                cornerRadius = CornerRadius(2f),
            )
        }
    }
    val opening = Rect(left - 2f, top - 5f, left + width + 2f, top + 5f)
    drawOval(
        brush =
            Brush.verticalGradient(
                listOf(palette.mouthTop, palette.mouthBottom),
                startY = opening.top,
                endY = opening.bottom,
            ),
        topLeft = opening.topLeft,
        size = opening.size,
    )
    drawOval(color = palette.mouthBorder, topLeft = opening.topLeft, size = opening.size, style = Stroke(1.5f))
}

private fun DrawScope.drawCollar(palette: ScenePalette) {
    drawRoundRect(
        color = palette.collarShadow,
        topLeft = Offset(66f, 47f),
        size = Size(88f, 11f),
        cornerRadius = CornerRadius(6f),
    )
    drawRoundRect(
        brush =
            Brush.horizontalGradient(
                0f to palette.collarStops[0],
                0.3f to palette.collarStops[1],
                0.48f to palette.collarStops[2],
                1f to palette.collarStops[3],
                startX = 66f,
                endX = 154f,
            ),
        topLeft = Offset(66f, 46f),
        size = Size(88f, 11f),
        cornerRadius = CornerRadius(6f),
    )
}

private fun DrawScope.drawBody(
    palette: ScenePalette,
    burstMillis: Float,
    level: Float,
    frontPhase: Float,
    backPhase: Float,
) {
    val waterTop = BODY_HEIGHT - (BODY_HEIGHT - WATER_TOP) * level
    val outline =
        Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = BOX_WIDTH,
                    bottom = BODY_HEIGHT,
                    topLeftCornerRadius = CornerRadius(110f, 120f),
                    topRightCornerRadius = CornerRadius(110f, 120f),
                    bottomRightCornerRadius = CornerRadius(46f),
                    bottomLeftCornerRadius = CornerRadius(46f),
                ),
            )
        }
    clipPath(outline) {
        drawRect(
            brush =
                Brush.horizontalGradient(
                    0f to palette.bodyStops[0],
                    0.12f to palette.bodyStops[1],
                    0.6f to palette.bodyStops[2],
                    1f to palette.bodyStops[3],
                    startX = 0f,
                    endX = BOX_WIDTH,
                ),
            size = Size(BOX_WIDTH, BODY_HEIGHT),
        )
        if (level > 0f) drawWater(palette, waterTop, rippleScale(burstMillis), frontPhase, backPhase)
        drawHighlights(palette, waterTop)
        drawRisingBubbles(palette, burstMillis)
        drawEdgeShading(palette)
    }
    drawPath(path = outline, color = palette.bodyBorder, style = Stroke(1.5f))
}

private fun DrawScope.drawWater(
    palette: ScenePalette,
    waterTop: Float,
    amplitude: Float,
    frontPhase: Float,
    backPhase: Float,
) {
    drawWavyWater(
        bounds = WaterBounds(left = 0f, right = BOX_WIDTH, surfaceY = waterTop, floor = BODY_HEIGHT),
        unit = 1f,
        frontPhase = frontPhase,
        backPhase = backPhase,
        body =
            Brush.verticalGradient(
                0f to palette.waterStops[0],
                0.5f to palette.waterStops[1],
                1f to palette.waterStops[2],
                startY = waterTop,
                endY = BODY_HEIGHT,
            ),
        wave = palette.waterStops[0],
        edge = palette.surfaceBorder,
        amplitude = amplitude,
    )
    drawRect(
        brush =
            Brush.horizontalGradient(
                0f to palette.waterShineLeft,
                0.2f to Color.Transparent,
                0.68f to Color.Transparent,
                1f to palette.waterShadeRight,
                startX = 0f,
                endX = BOX_WIDTH,
            ),
        topLeft = Offset(0f, waterTop),
        size = Size(BOX_WIDTH, BODY_HEIGHT - waterTop),
    )
}

private fun DrawScope.drawHighlights(
    palette: ScenePalette,
    waterTop: Float,
) {
    drawArc(
        color = palette.arcHighlight,
        startAngle = 185f,
        sweepAngle = 90f,
        useCenter = false,
        topLeft = Offset(23.5f, 17.5f),
        size = Size(77f, 77f),
        style = Stroke(3f),
    )
    drawRoundRect(
        brush =
            Brush.verticalGradient(
                0f to palette.barHighlightStops[0],
                0.7f to palette.barHighlightStops[1],
                1f to palette.barHighlightStops[2],
                startY = 96f,
                endY = 328f,
            ),
        topLeft = Offset(20f, 96f),
        size = Size(13f, 232f),
        cornerRadius = CornerRadius(7f),
    )
    drawRoundRect(
        color = palette.thinHighlight,
        topLeft = Offset(40f, 116f),
        size = Size(4f, 150f),
        cornerRadius = CornerRadius(2f),
    )
    drawRoundRect(
        color = palette.rightHighlight,
        topLeft = Offset(BOX_WIDTH - 21f, 110f),
        size = Size(7f, 190f),
        cornerRadius = CornerRadius(4f),
    )
    drawRect(
        brush =
            Brush.verticalGradient(
                listOf(Color.Transparent, palette.bottomGlow),
                startY = BODY_HEIGHT - 22f,
                endY = BODY_HEIGHT,
            ),
        topLeft = Offset(0f, BODY_HEIGHT - 22f),
        size = Size(BOX_WIDTH, 22f),
    )
    StillBubbles.filter { it.top >= waterTop + STILL_BUBBLE_DEPTH }.forEach { bubble ->
        drawOval(
            brush =
                Brush.radialGradient(
                    0f to palette.bubbleStops[0],
                    0.55f to palette.bubbleStops[1],
                    1f to palette.bubbleStops[2],
                    center = Offset(bubble.left + bubble.width * 0.32f, bubble.top + bubble.height * 0.28f),
                    radius = bubble.height * 0.8f,
                ),
            topLeft = bubble.topLeft,
            size = bubble.size,
        )
    }
}

private fun DrawScope.drawFloorShadow(palette: ScenePalette) {
    val centre = Offset(80f, 492f)
    val radius = 125f
    scale(scaleX = 1f, scaleY = 44f / 250f, pivot = centre) {
        drawCircle(
            brush =
                Brush.radialGradient(
                    listOf(palette.floorShadow, Color.Transparent),
                    center = centre,
                    radius = radius,
                ),
            radius = radius,
            center = centre,
        )
    }
}

private fun rippleScale(burstMillis: Float): Float {
    val progress = burstMillis / RIPPLE_MILLIS
    return when {
        progress >= 1f -> 1f
        progress < 0.25f -> lerp(1f, 1.7f, progress / 0.25f)
        progress < 0.55f -> lerp(1.7f, 0.75f, (progress - 0.25f) / 0.3f)
        else -> lerp(0.75f, 1f, (progress - 0.55f) / 0.45f)
    }
}

private fun lerp(
    from: Float,
    to: Float,
    fraction: Float,
): Float = from + (to - from) * fraction

private fun DrawScope.drawRisingBubbles(
    palette: ScenePalette,
    burstMillis: Float,
) {
    if (burstMillis >= BURST_MILLIS) return
    RisingBubbles.forEach { bubble ->
        val progress = ((burstMillis - bubble.delayMillis) / BUBBLE_MILLIS).coerceIn(0f, 1f)
        if (progress <= 0f || progress >= 1f) return@forEach
        val eased = 1f - (1f - progress) * (1f - progress)
        val alpha =
            when {
                progress < 0.15f -> lerp(0f, 0.95f, progress / 0.15f)
                progress < 0.85f -> lerp(0.95f, 0.8f, (progress - 0.15f) / 0.7f)
                else -> lerp(0.8f, 0f, (progress - 0.85f) / 0.15f)
            }
        val centre = Offset(bubble.x, bubble.startY - BUBBLE_RISE * eased)
        drawCircle(
            brush =
                Brush.radialGradient(
                    0f to palette.bubbleStops[0],
                    0.55f to palette.bubbleStops[1],
                    1f to palette.bubbleStops[2],
                    center = Offset(centre.x - bubble.size * 0.18f, centre.y - bubble.size * 0.22f),
                    radius = bubble.size * 0.8f,
                ),
            radius = bubble.size / 2,
            center = centre,
            alpha = alpha,
        )
    }
}

private fun DrawScope.drawEdgeShading(palette: ScenePalette) {
    drawRect(
        brush =
            Brush.horizontalGradient(
                listOf(palette.bodyShineLeft, Color.Transparent),
                startX = 0f,
                endX = 14f,
            ),
        size = Size(14f, BODY_HEIGHT),
    )
    drawRect(
        brush =
            Brush.horizontalGradient(
                listOf(Color.Transparent, palette.bodyShadeRight),
                startX = BOX_WIDTH - 18f,
                endX = BOX_WIDTH,
            ),
        topLeft = Offset(BOX_WIDTH - 18f, 0f),
        size = Size(18f, BODY_HEIGHT),
    )
    drawRect(
        brush =
            Brush.verticalGradient(
                listOf(Color.Transparent, palette.bodyShadeBottom),
                startY = BODY_HEIGHT - 14f,
                endY = BODY_HEIGHT,
            ),
        topLeft = Offset(0f, BODY_HEIGHT - 14f),
        size = Size(BOX_WIDTH, 14f),
    )
}

@Preview
@Composable
private fun BottlePreview() {
    ProvideMonoWaterTheme(useDark = false) {
        Box(modifier = Modifier.size(260.dp, 540.dp)) {
            Bottle(
                capPose = CapPose.Closed,
                modifier =
                    Modifier
                        .offset(x = 20.dp, y = 20.dp)
                        .size(MonoWaterDimens.bottleWidth, MonoWaterDimens.bottleHeight),
            )
        }
    }
}
