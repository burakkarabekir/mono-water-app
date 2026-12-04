package com.bksd.mono.water.water

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

@Immutable
data class TabletopFold(
    val hingeTop: Dp,
    val hingeBottom: Dp,
)

@Composable
expect fun rememberTabletopFold(): TabletopFold?
