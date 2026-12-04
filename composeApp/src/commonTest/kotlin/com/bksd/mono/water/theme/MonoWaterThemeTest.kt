package com.bksd.mono.water.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class MonoWaterThemeTest {
    private val theme = monoWaterTheme(FontFamily.Default)

    @Test
    fun `light colours follow the handoff`() {
        assertThat(LightMonoWaterColors.background).isEqualTo(Color(0xFFE6F2F5))
        assertThat(LightMonoWaterColors.text).isEqualTo(Color(0xFF0B2B3A))
        assertThat(LightMonoWaterColors.accent).isEqualTo(Color(0xFF0E6F94))
        assertThat(LightMonoWaterColors.orbGlassFill).isEqualTo(Color.White.copy(alpha = 0.62f))
        assertThat(LightMonoWaterColors.counterFill).isEqualTo(Color.White.copy(alpha = 0.55f))
    }

    @Test
    fun `light text colours are the ones measured to reach contrast`() {
        assertThat(LightMonoWaterColors.textSecondary).isEqualTo(Color(0xFF23434F))
        assertThat(LightMonoWaterColors.accentText).isEqualTo(Color(0xFF083F56))
        assertThat(GraphiteMonoWaterColors.accentText).isEqualTo(GraphiteMonoWaterColors.accent)
    }

    @Test
    fun `graphite colours follow the handoff`() {
        assertThat(GraphiteMonoWaterColors.background).isEqualTo(Color(0xFF0E1113))
        assertThat(GraphiteMonoWaterColors.text).isEqualTo(Color(0xFFF2F5F7))
        assertThat(GraphiteMonoWaterColors.textSecondary).isEqualTo(Color(0xFFA9B4BB))
        assertThat(GraphiteMonoWaterColors.accent).isEqualTo(Color(0xFF5CC8EC))
        assertThat(GraphiteMonoWaterColors.onAccent).isEqualTo(Color(0xFF0E1113))
        assertThat(GraphiteMonoWaterColors.orbGlassFill).isEqualTo(Color.White.copy(alpha = 0.08f))
    }

    @Test
    fun `shared roles map onto the bksd theme`() {
        assertThat(theme.light.colors.background).isEqualTo(LightMonoWaterColors.background)
        assertThat(theme.light.colors.onBackground).isEqualTo(LightMonoWaterColors.text)
        assertThat(theme.light.colors.onSurfaceVariant).isEqualTo(LightMonoWaterColors.textSecondary)
        assertThat(theme.dark.colors.accent).isEqualTo(GraphiteMonoWaterColors.accent)
        assertThat(theme.dark.colors.onAccent).isEqualTo(GraphiteMonoWaterColors.onAccent)
        assertThat(theme.light.glass.blurRadius).isEqualTo(20.dp)
        assertThat(theme.dark.glass.tint).isEqualTo(GraphiteMonoWaterColors.orbGlassFill)
    }

    @Test
    fun `type slots carry the design sizes`() {
        val type = theme.light.typography
        assertThat(type.headlineLarge.fontSize).isEqualTo(34.sp)
        assertThat(type.headlineLarge.lineHeight).isEqualTo(36.sp)
        assertThat(type.headlineLarge.fontWeight).isEqualTo(FontWeight.SemiBold)
        assertThat(type.labelMedium.fontSize).isEqualTo(13.sp)
        assertThat(type.titleMedium.fontSize).isEqualTo(17.sp)
        assertThat(type.bodyMedium.fontSize).isEqualTo(14.sp)
        assertThat(type.labelSmall.fontSize).isEqualTo(11.sp)
    }
}
