package com.bksd.mono.water.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.time.Instant

class SceneProgressTest {
    @Test
    fun `nothing logged is fully blurred with one bottle`() {
        assertThat(sceneFor(0)).isEqualTo(SceneProgress(18f, 18f, null))
    }

    @Test
    fun `partway clears in proportion`() {
        val scene = sceneFor(750)
        assertThat(scene.roomBlur).isEqualTo(11.25f)
        assertThat(scene.firstBottleBlur).isEqualTo(11.25f)
        assertThat(scene.secondBottleBlur).isNull()
    }

    @Test
    fun `two litres is one sharp bottle`() {
        assertThat(sceneFor(2_000)).isEqualTo(SceneProgress(0f, 0f, null))
    }

    @Test
    fun `past two litres a second blurred bottle joins a sharp scene`() {
        assertThat(sceneFor(2_250)).isEqualTo(SceneProgress(0f, 0f, 15.75f))
        assertThat(sceneFor(3_000)).isEqualTo(SceneProgress(0f, 0f, 9f))
    }

    @Test
    fun `four litres and beyond is two sharp bottles`() {
        assertThat(sceneFor(4_000)).isEqualTo(SceneProgress(0f, 0f, 0f))
        assertThat(sceneFor(4_500).bottleCount).isEqualTo(2)
        assertThat(sceneFor(9_000)).isEqualTo(SceneProgress(0f, 0f, 0f))
    }

    @Test
    fun `bubbles play only in sharp bottles`() {
        assertThat(bubblingBottles(1_500).any).isFalse()
        assertThat(bubblingBottles(2_000)).isEqualTo(BubbleBottles(first = true, second = false))
        assertThat(bubblingBottles(3_000)).isEqualTo(BubbleBottles(first = true, second = false))
        assertThat(bubblingBottles(4_250)).isEqualTo(BubbleBottles(first = true, second = true))
        assertThat(bubblingBottles(4_000).second).isTrue()
    }

    @Test
    fun `time until the next day is measured in the local zone`() {
        val instant = Instant.parse("2026-12-03T20:30:00Z")
        assertThat(millisUntilNextDay(instant, TimeZone.of("Europe/Istanbul"))).isEqualTo(30 * 60_000L)
        assertThat(millisUntilNextDay(instant, TimeZone.of("America/New_York"))).isEqualTo(510 * 60_000L)
    }

    @Test
    fun `a daylight saving day is an hour shorter`() {
        val startOfDay = Instant.parse("2026-03-08T05:00:00Z")
        assertThat(millisUntilNextDay(startOfDay, TimeZone.of("America/New_York"))).isEqualTo(23 * 3_600_000L)
    }
}
