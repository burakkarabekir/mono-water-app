package com.bksd.mono.water.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
class MonoWaterColors(
    val background: Color,
    val text: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentText: Color,
    val onAccent: Color,
    val glow: Color,
    val counterFill: Color,
    val counterBorder: Color,
    val orbRing: Color,
    val orbShadow: Color,
    val orbGlassFill: Color,
    val orbGlassBorder: Color,
    val orbWaterTop: Color,
    val orbWaterBottom: Color,
    val orbWaterEdge: Color,
    val orbShine: Color,
    val notificationFill: Color,
    val orbHalo: Color,
    val orbGlow: Color,
    val counterHalo: Color,
    val counterGlow: Color,
    val scene: ScenePalette,
)

val LightMonoWaterColors: MonoWaterColors =
    MonoWaterColors(
        background = Color(0xFFE6F2F5),
        text = Color(0xFF0B2B3A),
        textSecondary = Color(0xFF23434F),
        accent = Color(0xFF0E6F94),
        accentText = Color(0xFF083F56),
        onAccent = Color(0xFFFFFFFF),
        glow = Color(red = 78, green = 176, blue = 204),
        counterFill = Color.White.copy(alpha = 0.55f),
        counterBorder = Color.White.copy(alpha = 0.95f),
        orbRing = Color(0xFFFFFFFF),
        orbShadow = Color(red = 11, green = 60, blue = 82, alpha = 153),
        orbGlassFill = Color.White.copy(alpha = 0.62f),
        orbGlassBorder = Color.White.copy(alpha = 0.95f),
        orbWaterTop = Color(red = 120, green = 205, blue = 230, alpha = 191),
        orbWaterBottom = Color(red = 40, green = 150, blue = 195, alpha = 204),
        orbWaterEdge = Color.White.copy(alpha = 0.9f),
        orbShine = Color.White.copy(alpha = 0.85f),
        notificationFill = Color.White.copy(alpha = 0.86f),
        orbHalo = Color.White.copy(alpha = 0.4f),
        orbGlow = Color(red = 78, green = 176, blue = 204, alpha = 153),
        counterHalo = Color.White.copy(alpha = 0.5f),
        counterGlow = Color(red = 78, green = 176, blue = 204, alpha = 166),
        scene = LightScenePalette,
    )

val GraphiteMonoWaterColors: MonoWaterColors =
    MonoWaterColors(
        background = Color(0xFF0E1113),
        text = Color(0xFFF2F5F7),
        textSecondary = Color(0xFFA9B4BB),
        accent = Color(0xFF5CC8EC),
        accentText = Color(0xFF5CC8EC),
        onAccent = Color(0xFF0E1113),
        glow = Color(red = 92, green = 200, blue = 236),
        counterFill = Color.White.copy(alpha = 0.10f),
        counterBorder = Color.White.copy(alpha = 0.24f),
        orbRing = Color.White.copy(alpha = 0.92f),
        orbShadow = Color.Black.copy(alpha = 0.8f),
        orbGlassFill = Color.White.copy(alpha = 0.08f),
        orbGlassBorder = Color.White.copy(alpha = 0.28f),
        orbWaterTop = Color(red = 40, green = 160, blue = 205, alpha = 153),
        orbWaterBottom = Color(red = 14, green = 110, blue = 165, alpha = 217),
        orbWaterEdge = Color.White.copy(alpha = 0.6f),
        orbShine = Color.White.copy(alpha = 0.3f),
        notificationFill = Color(red = 38, green = 43, blue = 47, alpha = 224),
        orbHalo = Color(red = 92, green = 200, blue = 236, alpha = 46),
        orbGlow = Color(red = 92, green = 200, blue = 236, alpha = 102),
        counterHalo = Color(red = 92, green = 200, blue = 236, alpha = 41),
        counterGlow = Color(red = 92, green = 200, blue = 236, alpha = 115),
        scene = GraphiteScenePalette,
    )

val LocalMonoWaterColors = staticCompositionLocalOf { LightMonoWaterColors }
