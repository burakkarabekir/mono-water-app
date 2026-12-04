package com.bksd.mono.water.domain

const val SCALE_SPAN_ML = BLUR_REFERENCE_ML
const val SCALE_TICK_ML = 250
const val SCALE_LONG_TICK_ML = 500
private const val ML_PER_LITRE = 1_000

data class ScaleReading(
    val onSecondBottle: Boolean,
    val fraction: Float,
    val lowerLabelLitres: Int,
    val upperLabelLitres: Int,
)

fun scaleFor(totalMl: Int): ScaleReading {
    val onSecond = totalMl > SCALE_SPAN_ML
    val base = if (onSecond) SCALE_SPAN_ML else 0
    val baseLitres = base / ML_PER_LITRE
    return ScaleReading(
        onSecondBottle = onSecond,
        fraction = ((totalMl - base).toFloat() / SCALE_SPAN_ML).coerceIn(0f, 1f),
        lowerLabelLitres = baseLitres + 1,
        upperLabelLitres = baseLitres + 2,
    )
}

data class BottleFill(
    val first: Float,
    val second: Float,
)

fun fillFor(totalMl: Int): BottleFill =
    BottleFill(
        first = (totalMl.toFloat() / SCALE_SPAN_ML).coerceIn(0f, 1f),
        second = ((totalMl - SCALE_SPAN_ML).toFloat() / SCALE_SPAN_ML).coerceIn(0f, 1f),
    )

fun groupThousands(
    value: Int,
    separator: String,
): String =
    value
        .toString()
        .reversed()
        .chunked(3)
        .joinToString(separator.reversed())
        .reversed()
