package com.bksd.mono.water.water

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.bksd.components.GlassBackdropState
import com.bksd.components.glassBackdrop
import com.bksd.components.rememberGlassBackdropState
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.theme.MonoWaterDimens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme

private const val CSS_SIGMA_TO_RADIUS = 1.732f
private const val BLUR_MILLIS = 400
private const val SWAP_FADE_MILLIS = 200

@Composable
fun BottleScene(
    roomBlur: Float,
    firstBottleBlur: Float,
    secondBottleBlur: Float,
    sharp: Boolean,
    twoBottles: Boolean,
    single: BottlePlacement,
    pairFirst: BottlePlacement,
    pairSecond: BottlePlacement,
    pairOffstage: BottlePlacement,
    floorY: Dp,
    backdrop: GlassBackdropState,
    modifier: Modifier = Modifier,
    bubbles: BubbleBurst? = null,
    capPose: CapPose = CapPose.Closed,
    capOnSecond: Boolean = false,
    scale: ScaleDisplay = ScaleDisplay(),
    scaleEndLimit: Dp = Dp.Infinity,
    firstFill: Float = 1f,
    secondFill: Float = 1f,
    fastFill: Boolean = false,
) {
    val dimens = MonoWaterDimens
    val overdraw = dimens.sceneOverdraw
    val reduceMotion = Tokens.reduceMotion
    val wantsTwo = twoBottles

    var shownTwo by remember { mutableStateOf(wantsTwo) }
    val swapAlpha = remember { Animatable(1f) }
    LaunchedEffect(wantsTwo, reduceMotion) {
        if (shownTwo != wantsTwo) {
            if (reduceMotion) {
                swapAlpha.animateTo(0f, tween(SWAP_FADE_MILLIS))
                shownTwo = wantsTwo
                swapAlpha.animateTo(1f, tween(SWAP_FADE_MILLIS))
            } else {
                shownTwo = wantsTwo
            }
        }
    }

    val blurSpec = tween<Dp>(BLUR_MILLIS, easing = LinearOutSlowInEasing)
    val roomRest = roomBlur.dp * CSS_SIGMA_TO_RADIUS
    val firstRest = firstBottleBlur.dp * CSS_SIGMA_TO_RADIUS
    val secondRest = secondBottleBlur.dp * CSS_SIGMA_TO_RADIUS
    val roomRadius by animateDpAsState(if (sharp) 0.dp else roomRest, blurSpec)
    val firstRadius by animateDpAsState(if (sharp) 0.dp else firstRest, blurSpec)
    val secondRadius by animateDpAsState(if (sharp) 0.dp else secondRest, blurSpec)

    val firstTarget = if (shownTwo) pairFirst else single
    val secondTarget = if (shownTwo) pairSecond else pairOffstage
    val moveFloat = if (reduceMotion) snap() else Tokens.motion.slowSpatial.spec<Float>()
    val moveDp = if (reduceMotion) snap() else Tokens.motion.slowSpatial.spec<Dp>()
    val firstScale by animateFloatAsState(firstTarget.scale, moveFloat)
    val firstX by animateDpAsState(firstTarget.baseCenter.x, moveDp)
    val firstY by animateDpAsState(firstTarget.baseCenter.y, moveDp)
    val secondScale by animateFloatAsState(secondTarget.scale, moveFloat)
    val secondX by animateDpAsState(secondTarget.baseCenter.x, moveDp)
    val secondY by animateDpAsState(secondTarget.baseCenter.y, moveDp)
    val secondAlpha by animateFloatAsState(
        targetValue = if (shownTwo) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(BLUR_MILLIS),
    )

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .clipToBounds()
                .clearAndSetSemantics {}
                .glassBackdrop(backdrop)
                .background(Tokens.colors.background),
    ) {
        Blurred(
            radius = roomRadius,
            restRadius = roomRest,
            modifier =
                Modifier.layout { measurable, constraints ->
                    val extra = overdraw.roundToPx()
                    val placeable =
                        measurable.measure(
                            Constraints.fixed(constraints.maxWidth + extra * 2, constraints.maxHeight + extra * 2),
                        )
                    layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(-extra, -extra) }
                },
        ) {
            RoomBackdrop(single = single, floorY = floorY)
        }
        Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = swapAlpha.value }) {
            if (secondAlpha > 0f) {
                Blurred(
                    radius = secondRadius,
                    restRadius = secondRest,
                    unbounded = true,
                    modifier =
                        Modifier
                            .bottleAt(secondScale, DpOffset(secondX, secondY))
                            .graphicsLayer { alpha = secondAlpha },
                ) {
                    Bottle(
                        capPose = if (capOnSecond) capPose else CapPose.Closed,
                        burstToken = if (bubbles?.second == true) bubbles.token else 0,
                        fill = secondFill,
                        fastFill = fastFill,
                    )
                }
            }
            Blurred(
                radius = firstRadius,
                restRadius = firstRest,
                unbounded = true,
                modifier = Modifier.bottleAt(firstScale, DpOffset(firstX, firstY)),
            ) {
                Bottle(
                    capPose = if (capOnSecond) CapPose.Closed else capPose,
                    burstToken = if (bubbles?.first == true) bubbles.token else 0,
                    fill = firstFill,
                    fastFill = fastFill,
                )
            }
            val carryScale = if (scale.onSecondBottle) secondScale else firstScale
            val carryX = if (scale.onSecondBottle) secondX else firstX
            val carryY = if (scale.onSecondBottle) secondY else firstY
            TotalScale(
                visible = scale.visible,
                fraction = scale.fraction,
                totalText = scale.totalText,
                lowerLabel = scale.lowerLabel,
                upperLabel = scale.upperLabel,
                unit = carryScale,
                roomEnd = scaleEndLimit - (carryX + dimens.bottleWidth * carryScale / 2),
                modifier = Modifier.bottleAt(carryScale, DpOffset(carryX, carryY)),
            )
        }
    }
}

private fun Modifier.bottleAt(
    scale: Float,
    baseCenter: DpOffset,
): Modifier =
    offset(
        x = baseCenter.x - MonoWaterDimens.bottleWidth * scale / 2,
        y = baseCenter.y - MonoWaterDimens.bottleBaseY * scale,
    ).size(MonoWaterDimens.bottleWidth * scale, MonoWaterDimens.bottleHeight * scale)

@Preview
@Composable
private fun BottleScenePreview() {
    ProvideMonoWaterTheme(useDark = false) {
        Box(modifier = Modifier.size(390.dp, 844.dp)) {
            val layout =
                waterLayout(
                    androidx.compose.ui.unit
                        .DpSize(390.dp, 844.dp),
                    WaterInsets(),
                )
            BottleScene(
                roomBlur = 0f,
                firstBottleBlur = 0f,
                secondBottleBlur = 13.5f,
                sharp = false,
                twoBottles = true,
                single = layout.single,
                pairFirst = layout.pairFirst,
                pairSecond = layout.pairSecond,
                pairOffstage = layout.pairOffstage,
                floorY = layout.floorY,
                backdrop = rememberGlassBackdropState(),
            )
        }
    }
}
