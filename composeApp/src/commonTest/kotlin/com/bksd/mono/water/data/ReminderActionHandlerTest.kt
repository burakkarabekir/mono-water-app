package com.bksd.mono.water.data

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.bksd.mono.water.domain.EntrySource
import com.bksd.mono.water.domain.FakeEntryStore
import com.bksd.mono.water.domain.FakeReminderScheduler
import com.bksd.mono.water.domain.FakeWaterPrefs
import com.bksd.mono.water.domain.RefreshReminders
import com.bksd.mono.water.domain.ReminderChoice
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ReminderActionHandlerTest {
    private val store = FakeEntryStore()
    private val prefs = FakeWaterPrefs(amountMl = 300).apply { reminderChoice.value = ReminderChoice.On }
    private val scheduler = FakeReminderScheduler()
    private val handler = ReminderActionHandler(store, prefs, RefreshReminders(store, prefs, scheduler))

    @Test
    fun `add saves the usual amount as a reminder entry and re-plans`() =
        runTest {
            handler.onAction("reminder-0", REMINDER_ACTION_ADD)
            assertThat(store.entries.map { it.amountMl to it.source }).containsExactly(300 to EntrySource.Reminder)
            assertThat(scheduler.replaceCount).isEqualTo(1)
        }

    @Test
    fun `later saves nothing`() =
        runTest {
            handler.onAction("reminder-0", REMINDER_ACTION_LATER)
            assertThat(store.entries).isEmpty()
            assertThat(scheduler.replaceCount).isEqualTo(0)
        }
}
