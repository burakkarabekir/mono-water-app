package com.bksd.mono.water.water

import androidx.compose.runtime.staticCompositionLocalOf

expect val platformBlurs: Boolean

val LocalNativeBlur = staticCompositionLocalOf { platformBlurs }
