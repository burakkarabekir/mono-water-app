package com.bksd.mono.water.domain

class RecordingWaterHaptics : WaterHaptics {
    val calls = mutableListOf<String>()

    override fun step() {
        calls += "step"
    }

    override fun logged() {
        calls += "logged"
    }

    override suspend fun firstGlass() {
        calls += "firstGlass"
    }

    override fun pourStarted() {
        calls += "pourStarted"
    }

    override fun pourStopped() {
        calls += "pourStopped"
    }
}
