package com.bksd.mono.water.water

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import com.bksd.design.tokens.Tokens
import com.bksd.mono.water.theme.ProvideMonoWaterTheme

@Composable
fun CappedFontScale(
    max: Float,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(max)),
        content = content,
    )
}

@Preview(fontScale = 2f)
@Composable
private fun CappedFontScalePreview() {
    ProvideMonoWaterTheme(useDark = false) {
        CappedFontScale(max = 1.3f) {
            BasicText(text = "500", style = Tokens.typography.headlineLarge)
        }
    }
}
