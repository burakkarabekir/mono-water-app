package com.bksd.mono.water.data

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import com.bksd.foundation.Outcome
import com.bksd.mono.water.domain.PlannedReminder
import com.bksd.notifications.LocalNotification
import com.bksd.notifications.NotificationFault
import com.bksd.notifications.Notifier
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class NotifierReminderSchedulerTest {
    private class RecordingNotifier : Notifier {
        val scheduled = mutableListOf<Pair<LocalNotification, Duration>>()
        val cancelled = mutableListOf<String>()

        override suspend fun show(notification: LocalNotification): Outcome<Unit, NotificationFault> =
            Outcome.Success(Unit)

        override suspend fun schedule(
            notification: LocalNotification,
            after: Duration,
        ): Outcome<Unit, NotificationFault> {
            scheduled += notification to after
            return Outcome.Success(Unit)
        }

        override fun cancel(id: String) {
            cancelled += id
        }
    }

    private object Texts : ReminderTexts {
        override suspend fun title(index: Int) = "title ${index.mod(4)}"

        override suspend fun addAction(amountMl: Int) = "Add $amountMl ml"

        override suspend fun laterAction() = "Later"
    }

    private val now = Instant.parse("2026-12-03T04:00:00Z")

    @Test
    fun `the chain is scheduled with delays titles and actions`() =
        runTest {
            val notifier = RecordingNotifier()
            val scheduler = NotifierReminderScheduler(notifier, Texts, now = { now })
            scheduler.replaceAll(
                listOf(
                    PlannedReminder(slot = 0, at = now + 2.hours, amountMl = 300),
                    PlannedReminder(slot = 1, at = now + 26.hours, amountMl = 300),
                ),
            )
            assertThat(notifier.cancelled).hasSize(REMINDER_SLOTS)
            assertThat(notifier.scheduled.map { it.first.id }).containsExactly("reminder-0", "reminder-1")
            assertThat(notifier.scheduled.map { it.second }).containsExactly(2.hours, 26.hours)
            val first = notifier.scheduled.first().first
            assertThat(first.actions.map { it.id to it.title })
                .containsExactly("add" to "Add 300 ml", "later" to "Later")
            assertThat(notifier.scheduled.map { it.first.title }.distinct()).hasSize(2)
        }

    @Test
    fun `a time already past is not scheduled`() =
        runTest {
            val notifier = RecordingNotifier()
            NotifierReminderScheduler(notifier, Texts, now = { now })
                .replaceAll(listOf(PlannedReminder(slot = 0, at = now - 1.hours, amountMl = 250)))
            assertThat(notifier.scheduled.size).isEqualTo(0)
        }
}
