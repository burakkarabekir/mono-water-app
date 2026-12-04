package com.bksd.mono.water.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTodaySource(
    day: String = "2026-12-03",
) : TodaySource {
    val day = MutableStateFlow(day)

    override fun today(): Flow<String> = day
}
