package com.bksd.mono.water.water

sealed interface OrbGesture {
    data object Idle : OrbGesture

    data class Pressed(
        val startAmountMl: Int,
    ) : OrbGesture

    data class Dragging(
        val startAmountMl: Int,
    ) : OrbGesture

    data class Pouring(
        val amountMl: Int,
    ) : OrbGesture
}
