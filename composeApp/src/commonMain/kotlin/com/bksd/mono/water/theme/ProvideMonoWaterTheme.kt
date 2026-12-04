package com.bksd.mono.water.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.design.tokens.ProvideTheme
import com.bksd.design.tokens.Tokens

@Composable
fun ProvideMonoWaterTheme(
    useDark: Boolean,
    reduceMotion: Boolean = false,
    fontFamily: FontFamily = FontFamily.Default,
    content: @Composable () -> Unit,
) {
    val theme = remember(fontFamily) { monoWaterTheme(fontFamily) }
    val colors = if (useDark) GraphiteMonoWaterColors else LightMonoWaterColors
    ProvideTheme(theme = theme, useDark = useDark, reduceMotion = reduceMotion) {
        CompositionLocalProvider(LocalMonoWaterColors provides colors, content = content)
    }
}

@Preview
@Composable
private fun ProvideMonoWaterThemePreview() {
    ProvideMonoWaterTheme(useDark = true) {
        Box(
            modifier = Modifier.size(160.dp).background(Tokens.colors.background),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = "250",
                style = Tokens.typography.headlineLarge.copy(color = Tokens.colors.onBackground),
            )
        }
    }
}
