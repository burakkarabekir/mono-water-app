package com.bksd.mono.water.domain

import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant

class RefreshReminders(
    private val entryStore: EntryStore,
    private val prefs: WaterPrefs,
    private val scheduler: ReminderScheduler,
    private val now: () -> Instant = { Clock.System.now() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    suspend operator fun invoke() {
        if (prefs.reminderChoice.first() != ReminderChoice.On) {
            scheduler.cancelAll()
            return
        }
        val instant = now()
        val timeZone = zone()
        val usualMinute = usualFirstGlassMinute(entryStore.firstEntryTimes(USUAL_TIME_HISTORY_DAYS), timeZone)
        val loggedToday = entryStore.totalForDay(localDay(instant, timeZone)).first() > 0
        val amountMl = prefs.selectedAmountMl.first()
        scheduler.replaceAll(
            reminderTimes(instant, timeZone, usualMinute, loggedToday).mapIndexed { slot, at ->
                PlannedReminder(slot = slot, at = at, amountMl = amountMl)
            },
        )
    }
}
