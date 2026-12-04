package com.bksd.mono.water.data

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.bksd.haptics.HapticEffect
import com.bksd.haptics.testing.FakeHaptics
import com.bksd.haptics.testing.HapticCall
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BksdWaterHapticsTest {
    @Test
    fun `steps tick and logs tap firmly`() {
        val fake = FakeHaptics()
        val haptics = BksdWaterHaptics(fake)
        haptics.step()
        haptics.logged()
        assertThat(fake.calls).containsExactly(
            HapticCall.Played(HapticEffect.Tick),
            HapticCall.Played(HapticEffect.FirmTap),
        )
    }

    @Test
    fun `the first glass is two soft taps 120 ms apart`() =
        runTest {
            val fake = FakeHaptics()
            val haptics = BksdWaterHaptics(fake)
            launch { haptics.firstGlass() }
            runCurrent()
            assertThat(fake.calls).containsExactly(HapticCall.Played(HapticEffect.SoftTap))
            advanceTimeBy(FIRST_GLASS_GAP_MILLIS - 1)
            assertThat(fake.calls).containsExactly(HapticCall.Played(HapticEffect.SoftTap))
            advanceTimeBy(2)
            assertThat(fake.calls).containsExactly(
                HapticCall.Played(HapticEffect.SoftTap),
                HapticCall.Played(HapticEffect.SoftTap),
            )
        }

    @Test
    fun `pouring starts and stops the hum`() {
        val fake = FakeHaptics()
        val haptics = BksdWaterHaptics(fake)
        haptics.pourStarted()
        haptics.pourStopped()
        assertThat(fake.calls).containsExactly(HapticCall.HumStarted, HapticCall.HumStopped)
    }

    @Test
    fun `a phone without the hum gets nothing while pouring`() {
        val fake = FakeHaptics(supportsHum = false)
        val haptics = BksdWaterHaptics(fake)
        haptics.pourStarted()
        haptics.pourStopped()
        assertThat(fake.calls).isEmpty()
    }
}
