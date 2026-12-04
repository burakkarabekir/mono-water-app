package com.bksd.mono.water.water

import androidx.compose.runtime.Immutable

@Immutable
data class ScaleDisplay(
    val visible: Boolean = false,
    val onSecondBottle: Boolean = false,
    val fraction: Float = 0f,
    val totalText: String = "",
    val lowerLabel: String = "",
    val upperLabel: String = "",
)
