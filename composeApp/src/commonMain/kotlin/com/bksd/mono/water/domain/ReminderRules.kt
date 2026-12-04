package com.bksd.mono.water.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

enum class ReminderChoice { Unanswered, On, Off }

data class PlannedReminder(
    val slot: Int,
    val at: Instant,
    val amountMl: Int,
)

const val DEFAULT_REMINDER_MINUTE = 10 * 60
const val USUAL_TIME_MIN_DAYS = 3
const val USUAL_TIME_HISTORY_DAYS = 14
const val REMINDER_PROMPT_DAYS = 7
const val REMINDER_TITLE_COUNT = 4
private const val MINUTES_PER_HOUR = 60

val ReminderDayOffsets: List<Int> = listOf(0, 1, 2, 5, 8, 11, 18, 25, 32)

fun usualFirstGlassMinute(
    firstEntryMillis: List<Long>,
    zone: TimeZone,
): Int {
    if (firstEntryMillis.size < USUAL_TIME_MIN_DAYS) return DEFAULT_REMINDER_MINUTE
    val minutes =
        firstEntryMillis
            .map { millis ->
                val time = Instant.fromEpochMilliseconds(millis).toLocalDateTime(zone).time
                time.hour * MINUTES_PER_HOUR + time.minute
            }.sorted()
    val middle = minutes.size / 2
    return if (minutes.size % 2 == 1) minutes[middle] else (minutes[middle - 1] + minutes[middle]) / 2
}

fun reminderTimes(
    now: Instant,
    zone: TimeZone,
    usualMinute: Int,
    loggedToday: Boolean,
): List<Instant> {
    val today = now.toLocalDateTime(zone).date
    val time = LocalTime(hour = usualMinute / MINUTES_PER_HOUR, minute = usualMinute % MINUTES_PER_HOUR)
    val todayAhead = !loggedToday && today.atTime(time).toInstant(zone) > now
    val firstDay = if (todayAhead) today else today.plus(1, DateTimeUnit.DAY)
    return ReminderDayOffsets.map { offset -> firstDay.plus(offset, DateTimeUnit.DAY).atTime(time).toInstant(zone) }
}

fun reminderPromptVisible(
    choice: ReminderChoice,
    loggedDays: Int,
    promptSince: String?,
    today: String,
): Boolean {
    if (choice != ReminderChoice.Unanswered || loggedDays < 1) return false
    if (promptSince == null) return true
    return LocalDate.parse(promptSince).daysUntil(LocalDate.parse(today)) < REMINDER_PROMPT_DAYS
}
