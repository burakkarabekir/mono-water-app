package com.bksd.mono.water.data

import com.bksd.mono.water.domain.TodaySource
import com.bksd.mono.water.domain.localDay
import com.bksd.mono.water.domain.millisUntilNextDay
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

private const val AFTER_MIDNIGHT_MILLIS = 1_000L

class ClockTodaySource(
    private val now: () -> Instant = { Clock.System.now() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) : TodaySource {
    override fun today(): Flow<String> =
        flow {
            while (true) {
                val instant = now()
                val timeZone = zone()
                emit(localDay(instant, timeZone))
                delay((millisUntilNextDay(instant, timeZone) + AFTER_MIDNIGHT_MILLIS).milliseconds)
            }
        }.distinctUntilChanged()
}
