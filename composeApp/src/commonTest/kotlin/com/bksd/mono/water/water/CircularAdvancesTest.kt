package com.bksd.mono.water.water

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import kotlin.test.Test

class CircularAdvancesTest {
    @Test
    fun `equal glyphs are spread evenly round the circle`() {
        val centres = circularAdvances(widths = listOf(10f, 10f, 10f, 10f), circumference = 100f)
        assertThat(centres).isEqualTo(listOf(12.5f, 37.5f, 62.5f, 87.5f))
    }

    @Test
    fun `the last glyph ends where the first begins`() {
        val widths = "DOKUN EKLE · KAYDIR AYARLA · BASILI TUT DOLDUR ·".map { if (it == ' ') 3f else 7f }
        val circumference = 389.6f
        val centres = circularAdvances(widths, circumference)
        val spacing = (circumference - widths.sum()) / widths.size
        val end = centres.last() + (widths.last() + spacing) / 2
        assertThat(end).isBetween(circumference - 0.01f, circumference + 0.01f)
    }

    @Test
    fun `no glyphs give no positions`() {
        assertThat(circularAdvances(emptyList(), 100f)).isEmpty()
    }
}
