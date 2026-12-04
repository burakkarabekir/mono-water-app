package com.bksd.mono.water.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.time.Instant

class AmountAndDayTest {
    private val istanbul = TimeZone.of("Europe/Istanbul")
    private val newYork = TimeZone.of("America/New_York")

    @Test
    fun `a minute before midnight is still the old day`() {
        assertThat(localDay(Instant.parse("2026-12-03T20:59:00Z"), istanbul)).isEqualTo("2026-12-03")
    }

    @Test
    fun `midnight starts the new day`() {
        assertThat(localDay(Instant.parse("2026-12-03T21:00:00Z"), istanbul)).isEqualTo("2026-12-04")
    }

    @Test
    fun `half past midnight belongs to the new day`() {
        assertThat(localDay(Instant.parse("2026-12-03T21:30:00Z"), istanbul)).isEqualTo("2026-12-04")
    }

    @Test
    fun `the same instant is another day in another zone`() {
        assertThat(localDay(Instant.parse("2026-12-03T21:30:00Z"), newYork)).isEqualTo("2026-12-03")
    }

    @Test
    fun `amounts are coerced to the step grid and range`() {
        assertThat(coerceAmount(275)).isEqualTo(300)
        assertThat(coerceAmount(260)).isEqualTo(250)
        assertThat(coerceAmount(10)).isEqualTo(50)
        assertThat(coerceAmount(900)).isEqualTo(500)
    }

    @Test
    fun `amounts format as plain millilitres`() {
        assertThat(formatAmount(250)).isEqualTo("250")
    }
}
