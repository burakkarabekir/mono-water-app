package com.bksd.mono.water.domain

const val BLUR_REFERENCE_ML = 2_000
const val EMPTY_BLUR = 18f

data class SceneProgress(
    val roomBlur: Float,
    val firstBottleBlur: Float,
    val secondBottleBlur: Float?,
) {
    val bottleCount: Int get() = if (secondBottleBlur == null) 1 else 2
}

data class BubbleBottles(
    val first: Boolean,
    val second: Boolean,
) {
    val any: Boolean get() = first || second
}

fun blurLevel(amountMl: Int): Float = EMPTY_BLUR * (1f - amountMl.toFloat() / BLUR_REFERENCE_ML).coerceAtLeast(0f)

fun sceneFor(totalMl: Int): SceneProgress =
    if (totalMl <= BLUR_REFERENCE_ML) {
        val level = blurLevel(totalMl)
        SceneProgress(roomBlur = level, firstBottleBlur = level, secondBottleBlur = null)
    } else {
        SceneProgress(
            roomBlur = 0f,
            firstBottleBlur = 0f,
            secondBottleBlur = blurLevel(totalMl - BLUR_REFERENCE_ML),
        )
    }

fun bubblingBottles(totalAfterLogMl: Int): BubbleBottles =
    BubbleBottles(
        first = totalAfterLogMl >= BLUR_REFERENCE_ML,
        second = totalAfterLogMl >= BLUR_REFERENCE_ML * 2,
    )
