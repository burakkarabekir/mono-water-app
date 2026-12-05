package com.bksd.mono.water.water

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.bksd.mono.water.theme.MonoWaterDimens

enum class WaterArrangement { Tall, Short, Tabletop }

@Immutable
data class WaterInsets(
    val top: Dp = 0.dp,
    val bottom: Dp = 0.dp,
    val start: Dp = 0.dp,
    val end: Dp = 0.dp,
)

@Immutable
data class BottlePlacement(
    val scale: Float,
    val baseCenter: DpOffset,
)

@Immutable
data class WaterLayout(
    val arrangement: WaterArrangement,
    val bottleScale: Float,
    val bottleBaseCenter: DpOffset,
    val pairFirst: BottlePlacement,
    val pairSecond: BottlePlacement,
    val pairOffstage: BottlePlacement,
    val floorY: Dp,
    val orbTopLeft: DpOffset,
    val counterTopLeft: DpOffset,
    val privacyTopLeft: DpOffset,
    val scaleEndLimit: Dp,
)

private const val SHORT_BELOW_SCALE = 0.6f
private val TopInsetMargin = 12.dp
private val EdgeInsetMargin = 8.dp
private val ShortTopPadding = 16.dp
private val ShortBottleOrbGap = 16.dp
private const val MIN_BOTTLE_SCALE = 0.1f
private const val MIN_TABLETOP_SCALE = 0.3f
private val HingeGap = 16.dp
private const val PAIR_SCALE = 0.72f
private const val PAIR_SHIFT = 84f
private const val PAIR_OFFSTAGE_SHIFT = 260f
private const val PAIR_WIDTH = PAIR_SHIFT * 2 + 220f * PAIR_SCALE

val WaterLayout.single: BottlePlacement get() = BottlePlacement(bottleScale, bottleBaseCenter)

private data class Pair3(
    val first: BottlePlacement,
    val second: BottlePlacement,
    val offstage: BottlePlacement,
)

private fun pairPlacements(
    singleScale: Float,
    baseCenter: DpOffset,
    availableWidth: Dp,
): Pair3 {
    val unit = minOf(singleScale, availableWidth.value / PAIR_WIDTH).coerceAtLeast(MIN_BOTTLE_SCALE)
    val scale = PAIR_SCALE * unit

    fun at(shift: Float) = BottlePlacement(scale, DpOffset(baseCenter.x + (shift * unit).dp, baseCenter.y))
    return Pair3(at(-PAIR_SHIFT), at(PAIR_SHIFT), at(PAIR_OFFSTAGE_SHIFT))
}

private fun tabletopLayout(
    window: DpSize,
    insets: WaterInsets,
    fold: TabletopFold,
): WaterLayout? {
    val dimens = MonoWaterDimens
    val top = max(ShortTopPadding, insets.top + TopInsetMargin)
    val bottom = max(ShortTopPadding, insets.bottom + EdgeInsetMargin)
    val endPadding = max(dimens.contentSide, insets.end + EdgeInsetMargin)
    val startPadding = max(dimens.contentSide, insets.start + EdgeInsetMargin)
    val orbBlockHeight = dimens.orbSize + dimens.orbFeedbackGap + dimens.feedbackHeight
    val bottleBottom = fold.hingeTop - HingeGap
    val scale = ((bottleBottom - top) / dimens.bottleHeight).coerceAtMost(1f)
    val lowerTop = fold.hingeBottom + HingeGap
    val lowerHeight = window.height - bottom - lowerTop
    if (scale < MIN_TABLETOP_SCALE || lowerHeight < orbBlockHeight) return null
    val baseY = bottleBottom - (dimens.bottleHeight - dimens.bottleBaseY) * scale
    val baseCenter = DpOffset(window.width / 2, baseY)
    val pair = pairPlacements(scale, baseCenter, window.width - EdgeInsetMargin * 2)
    return WaterLayout(
        arrangement = WaterArrangement.Tabletop,
        bottleScale = scale,
        bottleBaseCenter = baseCenter,
        pairFirst = pair.first,
        pairSecond = pair.second,
        pairOffstage = pair.offstage,
        floorY = baseY - dimens.floorAboveBase * scale,
        orbTopLeft = DpOffset((window.width - dimens.orbSize) / 2, lowerTop + (lowerHeight - orbBlockHeight) / 2),
        counterTopLeft = DpOffset(window.width - endPadding - dimens.counterSize, top),
        privacyTopLeft = DpOffset(startPadding, top),
        scaleEndLimit = window.width - max(EdgeInsetMargin, insets.end + EdgeInsetMargin),
    )
}

fun waterLayout(
    window: DpSize,
    insets: WaterInsets,
    fold: TabletopFold? = null,
): WaterLayout {
    fold?.let { tabletopLayout(window, insets, it) }?.let { return it }
    val dimens = MonoWaterDimens
    val topPadding = max(dimens.contentTop, insets.top + TopInsetMargin)
    val bottomPadding = max(dimens.contentBottom, insets.bottom + EdgeInsetMargin)
    val startPadding = max(dimens.contentSide, insets.start + EdgeInsetMargin)
    val endPadding = max(dimens.contentSide, insets.end + EdgeInsetMargin)
    val orbBlockHeight = dimens.orbSize + dimens.orbFeedbackGap + dimens.feedbackHeight

    val tallOrbTop = window.height - bottomPadding - orbBlockHeight
    val tallBottleTop = topPadding + dimens.bottleTopFromContentTop
    val tallScale = ((tallOrbTop - dimens.bottleOrbGap - tallBottleTop) / dimens.bottleBaseY).coerceAtMost(1f)

    if (tallScale >= SHORT_BELOW_SCALE) {
        val baseY = tallBottleTop + dimens.bottleBaseY * tallScale
        val baseCenter = DpOffset(window.width / 2, baseY)
        val pair = pairPlacements(tallScale, baseCenter, window.width - EdgeInsetMargin * 2)
        return WaterLayout(
            arrangement = WaterArrangement.Tall,
            bottleScale = tallScale,
            bottleBaseCenter = baseCenter,
            pairFirst = pair.first,
            pairSecond = pair.second,
            pairOffstage = pair.offstage,
            floorY = baseY - dimens.floorAboveBase * tallScale,
            orbTopLeft = DpOffset((window.width - dimens.orbSize) / 2, tallOrbTop),
            counterTopLeft = DpOffset(window.width - endPadding - dimens.counterSize, topPadding),
            privacyTopLeft = DpOffset(startPadding, topPadding),
            scaleEndLimit = window.width - max(EdgeInsetMargin, insets.end + EdgeInsetMargin),
        )
    }

    val shortTop = max(ShortTopPadding, insets.top + TopInsetMargin)
    val orbLeft = window.width - endPadding - dimens.orbSize
    val orbAreaTop = shortTop + dimens.counterSize
    val orbAreaHeight = window.height - bottomPadding - orbAreaTop
    val orbTop = orbAreaTop + ((orbAreaHeight - orbBlockHeight) / 2).coerceAtLeast(0.dp)
    val bottleAreaWidth = (orbLeft - ShortBottleOrbGap - startPadding).coerceAtLeast(0.dp)
    val bottleAreaHeight = (window.height - shortTop - bottomPadding).coerceAtLeast(0.dp)
    val scale =
        minOf(1f, bottleAreaHeight / dimens.bottleHeight, bottleAreaWidth / dimens.bottleWidth)
            .coerceAtLeast(MIN_BOTTLE_SCALE)
    val baseY = shortTop + (bottleAreaHeight - dimens.bottleHeight * scale) / 2 + dimens.bottleBaseY * scale
    val baseCenter = DpOffset(startPadding + bottleAreaWidth / 2, baseY)
    val pair = pairPlacements(scale, baseCenter, bottleAreaWidth)
    return WaterLayout(
        arrangement = WaterArrangement.Short,
        bottleScale = scale,
        bottleBaseCenter = baseCenter,
        pairFirst = pair.first,
        pairSecond = pair.second,
        pairOffstage = pair.offstage,
        floorY = baseY - dimens.floorAboveBase * scale,
        orbTopLeft = DpOffset(orbLeft, orbTop),
        counterTopLeft = DpOffset(window.width - endPadding - dimens.counterSize, shortTop),
        privacyTopLeft = DpOffset(startPadding, shortTop),
        scaleEndLimit = orbLeft - EdgeInsetMargin,
    )
}
