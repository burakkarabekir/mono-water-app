package com.bksd.mono.water.domain

interface WaterHaptics {
    fun step()

    fun logged()

    suspend fun firstGlass()

    fun pourStarted()

    fun pourStopped()
}
