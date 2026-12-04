package com.bksd.mono.water.water

fun circularAdvances(
    widths: List<Float>,
    circumference: Float,
): List<Float> {
    if (widths.isEmpty()) return emptyList()
    val spacing = (circumference - widths.sum()) / widths.size
    var cursor = 0f
    return widths.map { width ->
        val centre = cursor + (width + spacing) / 2
        cursor += width + spacing
        centre
    }
}
