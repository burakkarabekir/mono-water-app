package com.bksd.mono.water.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class TotalScaleTest {
    @Test
    fun `up to two litres the scale is on the single bottle`() {
        assertThat(scaleFor(0)).isEqualTo(ScaleReading(false, 0f, 1, 2))
        assertThat(scaleFor(1_250)).isEqualTo(ScaleReading(false, 0.625f, 1, 2))
        assertThat(scaleFor(2_000)).isEqualTo(ScaleReading(false, 1f, 1, 2))
    }

    @Test
    fun `past two litres the second bottle counts from two to four`() {
        assertThat(scaleFor(2_750)).isEqualTo(ScaleReading(true, 0.375f, 3, 4))
        assertThat(scaleFor(4_000)).isEqualTo(ScaleReading(true, 1f, 3, 4))
    }

    @Test
    fun `past four litres the marker stays at the top`() {
        assertThat(scaleFor(4_500)).isEqualTo(ScaleReading(true, 1f, 3, 4))
    }

    @Test
    fun `thousands are grouped with the given separator`() {
        assertThat(groupThousands(0, ",")).isEqualTo("0")
        assertThat(groupThousands(750, ",")).isEqualTo("750")
        assertThat(groupThousands(1_250, ",")).isEqualTo("1,250")
        assertThat(groupThousands(1_250, ".")).isEqualTo("1.250")
        assertThat(groupThousands(12_500, ",")).isEqualTo("12,500")
        assertThat(groupThousands(1_000_000, ",")).isEqualTo("1,000,000")
    }

    @Test
    fun `the first bottle fills to two litres and the second from two to four`() {
        assertThat(fillFor(0)).isEqualTo(BottleFill(0f, 0f))
        assertThat(fillFor(1_000)).isEqualTo(BottleFill(0.5f, 0f))
        assertThat(fillFor(2_000)).isEqualTo(BottleFill(1f, 0f))
        assertThat(fillFor(2_500)).isEqualTo(BottleFill(1f, 0.25f))
        assertThat(fillFor(5_000)).isEqualTo(BottleFill(1f, 1f))
    }
}
