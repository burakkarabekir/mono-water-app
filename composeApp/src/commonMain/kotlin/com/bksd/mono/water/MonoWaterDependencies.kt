package com.bksd.mono.water

import androidx.compose.runtime.Immutable
import com.bksd.foundation.coroutines.DispatcherProvider
import com.bksd.mono.water.domain.EntryStore
import com.bksd.mono.water.domain.RefreshReminders
import com.bksd.mono.water.domain.TodaySource
import com.bksd.mono.water.domain.WaterHaptics
import com.bksd.mono.water.domain.WaterPrefs

@Immutable
class MonoWaterDependencies(
    val entryStore: EntryStore,
    val prefs: WaterPrefs,
    val todaySource: TodaySource,
    val haptics: WaterHaptics,
    val refreshReminders: RefreshReminders,
    val dispatcherProvider: DispatcherProvider = DispatcherProvider(),
)
