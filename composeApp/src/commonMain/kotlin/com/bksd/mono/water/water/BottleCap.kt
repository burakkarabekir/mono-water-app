package com.bksd.mono.water.water

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.theme.LocalMonoWaterColors
import com.bksd.mono.water.theme.ProvideMonoWaterTheme

private const val CAP_WIDTH = 78f
private const val CAP_HEIGHT = 46f
private const val RIDGE_PERIOD = 9f
private const val RIDGE_SHIFT = 72f
private const val RAISED_LIFT = 12f
private const val OFF_SHIFT_X = 62f
private const val OFF_LIFT = 66f
private const val OFF_ROTATION = 22f
private const val TWIST_MILLIS = 420
private const val CALM_FADE_MILLIS = 200

private fun poseSpec(
    from: CapPose,
    to: CapPose,
): FiniteAnimationSpec<Float> =
    if (from == CapPose.Off || to == CapPose.Off) {
        spring(dampingRatio = 0.7f, stiffness = 300f)
    } else {
        tween(TWIST_MILLIS, easing = FastOutSlowInEasing)
    }

@Composable
fun BottleCap(
    pose: CapPose,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMonoWaterColors.current.scene
    val reduceMotion = Tokens.reduceMotion
    val transition = updateTransition(targetState = pose)
    val lift by transition.animateFloat(transitionSpec = { poseSpec(initialState, targetState) }) { target ->
        if (target == CapPose.Closed) 0f else 1f
    }
    val away by transition.animateFloat(transitionSpec = { poseSpec(initialState, targetState) }) { target ->
        if (target == CapPose.Off) 1f else 0f
    }
    val ridgeOffset by transition.animateFloat(
        transitionSpec = { tween(TWIST_MILLIS, easing = FastOutSlowInEasing) },
    ) { target ->
        if (target == CapPose.Closed) 0f else RIDGE_SHIFT
    }
    val calmAlpha by transition.animateFloat(transitionSpec = { tween(CALM_FADE_MILLIS) }) { target ->
        if (target == CapPose.Closed) 1f else 0f
    }
    Canvas(
        modifier =
            modifier.graphicsLayer {
                val unit = size.width / CAP_WIDTH
                if (reduceMotion) {
                    alpha = calmAlpha
                } else {
                    translationX = OFF_SHIFT_X * away * unit
                    translationY = (RAISED_LIFT * lift * (1f - away) + OFF_LIFT * away) * -unit
                    rotationZ = OFF_ROTATION * away
                }
            },
    ) {
        val unit = size.width / CAP_WIDTH
        scale(scale = unit, pivot = Offset.Zero) {
            val body =
                Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = 0f,
                            top = 0f,
                            right = CAP_WIDTH,
                            bottom = CAP_HEIGHT,
                            topLeftCornerRadius = CornerRadius(12f),
                            topRightCornerRadius = CornerRadius(12f),
                            bottomRightCornerRadius = CornerRadius(5f),
                            bottomLeftCornerRadius = CornerRadius(5f),
                        ),
                    )
                }
            clipPath(body) {
                drawRect(
                    brush =
                        Brush.horizontalGradient(
                            0f to palette.capStops[0],
                            0.28f to palette.capStops[1],
                            0.44f to palette.capStops[2],
                            0.62f to palette.capStops[3],
                            1f to palette.capStops[4],
                            startX = 0f,
                            endX = CAP_WIDTH,
                        ),
                    size = Size(CAP_WIDTH, CAP_HEIGHT),
                )
                var x = -80f + (if (reduceMotion) 0f else ridgeOffset) % RIDGE_PERIOD
                while (x < CAP_WIDTH + 80f) {
                    drawRect(color = palette.capRidgeDark, topLeft = Offset(x, 11f), size = Size(2f, CAP_HEIGHT - 16f))
                    drawRect(
                        color = palette.capRidgeLight,
                        topLeft = Offset(x + 2f, 11f),
                        size = Size(2f, CAP_HEIGHT - 16f),
                    )
                    x += RIDGE_PERIOD
                }
                drawRect(color = palette.capLip, size = Size(CAP_WIDTH, 10f))
                drawRect(color = palette.capLipLine, topLeft = Offset(0f, 9f), size = Size(CAP_WIDTH, 1f))
                drawRect(color = palette.capTopShine, size = Size(CAP_WIDTH, 2f))
                drawRect(
                    brush =
                        Brush.verticalGradient(
                            0f to palette.capRidgeDark.copy(alpha = 0f),
                            1f to palette.capRidgeDark.copy(alpha = 0.45f),
                            startY = CAP_HEIGHT - 10f,
                            endY = CAP_HEIGHT,
                        ),
                    topLeft = Offset(0f, CAP_HEIGHT - 10f),
                    size = Size(CAP_WIDTH, 10f),
                )
            }
        }
    }
}

@Preview
@Composable
private fun BottleCapPreview() {
    ProvideMonoWaterTheme(useDark = false) {
        BottleCap(pose = CapPose.Closed, modifier = Modifier.size(width = 156.dp, height = 92.dp))
    }
}
