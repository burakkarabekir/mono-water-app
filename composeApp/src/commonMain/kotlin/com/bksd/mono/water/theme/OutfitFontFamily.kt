package com.bksd.mono.water.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.bksd.mono.water.resources.Res
import com.bksd.mono.water.resources.outfit
import org.jetbrains.compose.resources.Font

@Composable
fun outfitFontFamily(): FontFamily =
    FontFamily(
        Font(
            resource = Res.font.outfit,
            weight = FontWeight.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Normal.weight)),
        ),
        Font(
            resource = Res.font.outfit,
            weight = FontWeight.Medium,
            variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Medium.weight)),
        ),
        Font(
            resource = Res.font.outfit,
            weight = FontWeight.SemiBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.SemiBold.weight)),
        ),
    )
