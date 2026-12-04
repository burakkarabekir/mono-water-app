package com.bksd.mono.water

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.bksd.design.tokens.systemReduceMotion
import com.bksd.mono.water.theme.ProvideMonoWaterTheme
import com.bksd.mono.water.theme.outfitFontFamily
import com.bksd.mono.water.water.WaterRoot

@Composable
fun App(dependencies: MonoWaterDependencies) {
    ProvideMonoWaterTheme(
        useDark = isSystemInDarkTheme(),
        reduceMotion = systemReduceMotion(),
        fontFamily = outfitFontFamily(),
    ) {
        WaterRoot(dependencies)
    }
}
