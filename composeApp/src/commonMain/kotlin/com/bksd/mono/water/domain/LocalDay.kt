package com.bksd.mono.water.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun localDay(
    instant: Instant,
    zone: TimeZone,
): String = instant.toLocalDateTime(zone).date.toString()

fun millisUntilNextDay(
    instant: Instant,
    zone: TimeZone,
): Long {
    val tomorrow = instant.toLocalDateTime(zone).date.plus(1, DateTimeUnit.DAY)
    return (tomorrow.atStartOfDayIn(zone) - instant).inWholeMilliseconds
}
