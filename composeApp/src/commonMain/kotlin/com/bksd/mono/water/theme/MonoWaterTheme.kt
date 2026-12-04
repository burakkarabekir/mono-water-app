package com.bksd.mono.water.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bksd.design.tokens.ColorTokens
import com.bksd.design.tokens.DesignTokens
import com.bksd.design.tokens.GlassTokens
import com.bksd.design.tokens.Theme
import com.bksd.design.tokens.TypographyTokens
import com.bksd.design.tokens.baselineTheme

fun monoWaterTheme(fontFamily: FontFamily): Theme =
    Theme(
        light = monoWaterTokens(baselineTheme.light, LightMonoWaterColors, fontFamily),
        dark = monoWaterTokens(baselineTheme.dark, GraphiteMonoWaterColors, fontFamily),
    )

private fun monoWaterTokens(
    base: DesignTokens,
    colors: MonoWaterColors,
    fontFamily: FontFamily,
): DesignTokens =
    DesignTokens(
        colors =
            ColorTokens(
                background = colors.background,
                onBackground = colors.text,
                surface = colors.background,
                onSurface = colors.text,
                surfaceVariant = base.colors.surfaceVariant,
                onSurfaceVariant = colors.textSecondary,
                accent = colors.accent,
                onAccent = colors.onAccent,
                outline = base.colors.outline,
                error = base.colors.error,
                onError = base.colors.onError,
                scrim = base.colors.scrim,
            ),
        typography = monoWaterTypography(base.typography, fontFamily),
        spacing = base.spacing,
        shapes = base.shapes,
        motion = base.motion,
        glass =
            GlassTokens(
                tint = colors.orbGlassFill,
                blurRadius = MonoWaterDimens.orbBlur,
                edgeHighlight = colors.orbGlassBorder,
                edgeShade = colors.orbGlassBorder,
            ),
    )

private fun monoWaterTypography(
    base: TypographyTokens,
    fontFamily: FontFamily,
): TypographyTokens {
    fun TextStyle.outfit(): TextStyle = copy(fontFamily = fontFamily)
    return TypographyTokens(
        displayLarge = base.displayLarge.outfit(),
        displayMedium = base.displayMedium.outfit(),
        displaySmall = base.displaySmall.outfit(),
        headlineLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontSize = 34.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.01).em,
            ),
        headlineMedium = base.headlineMedium.outfit(),
        headlineSmall = base.headlineSmall.outfit(),
        titleLarge = base.titleLarge.outfit(),
        titleMedium = TextStyle(fontFamily = fontFamily, fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.outfit(),
        bodyLarge = base.bodyLarge.outfit(),
        bodyMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            ),
        bodySmall = base.bodySmall.outfit(),
        labelLarge = base.labelLarge.outfit(),
        labelMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
        labelSmall = TextStyle(fontFamily = fontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
    )
}
