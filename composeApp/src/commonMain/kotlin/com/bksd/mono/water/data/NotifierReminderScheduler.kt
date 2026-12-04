package com.bksd.mono.water.data

import com.bksd.mono.water.domain.PlannedReminder
import com.bksd.mono.water.domain.ReminderScheduler
import com.bksd.notifications.LocalNotification
import com.bksd.notifications.NotificationAction
import com.bksd.notifications.Notifier
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

const val REMINDER_ID_PREFIX = "reminder-"
const val REMINDER_SLOTS = 10
const val REMINDER_ACTION_ADD = "add"
const val REMINDER_ACTION_LATER = "later"

class NotifierReminderScheduler(
    private val notifier: Notifier,
    private val texts: ReminderTexts,
    private val now: () -> Instant = { Clock.System.now() },
) : ReminderScheduler {
    override suspend fun replaceAll(reminders: List<PlannedReminder>) {
        cancelAll()
        val instant = now()
        val epochDay = (instant.toEpochMilliseconds() / 1.days.inWholeMilliseconds).toInt()
        reminders.take(REMINDER_SLOTS).forEach { reminder ->
            if (reminder.at <= instant) return@forEach
            notifier.schedule(
                notification =
                    LocalNotification(
                        id = REMINDER_ID_PREFIX + reminder.slot,
                        title = texts.title(epochDay + reminder.slot),
                        body = "",
                        actions =
                            listOf(
                                NotificationAction(REMINDER_ACTION_ADD, texts.addAction(reminder.amountMl)),
                                NotificationAction(REMINDER_ACTION_LATER, texts.laterAction()),
                            ),
                    ),
                after = reminder.at - instant,
            )
        }
    }

    override suspend fun cancelAll() {
        repeat(REMINDER_SLOTS) { slot -> notifier.cancel(REMINDER_ID_PREFIX + slot) }
    }
}
