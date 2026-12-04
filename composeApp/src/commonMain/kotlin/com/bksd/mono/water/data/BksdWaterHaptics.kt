package com.bksd.mono.water.data

import com.bksd.haptics.HapticEffect
import com.bksd.haptics.Haptics
import com.bksd.mono.water.domain.WaterHaptics
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

const val FIRST_GLASS_GAP_MILLIS = 120L

class BksdWaterHaptics(
    private val haptics: Haptics,
) : WaterHaptics {
    override fun step() = haptics.play(HapticEffect.Tick)

    override fun logged() = haptics.play(HapticEffect.FirmTap)

    override suspend fun firstGlass() {
        haptics.play(HapticEffect.SoftTap)
        delay(FIRST_GLASS_GAP_MILLIS.milliseconds)
        haptics.play(HapticEffect.SoftTap)
    }

    override fun pourStarted() = haptics.startHum()

    override fun pourStopped() = haptics.stopHum()
}
