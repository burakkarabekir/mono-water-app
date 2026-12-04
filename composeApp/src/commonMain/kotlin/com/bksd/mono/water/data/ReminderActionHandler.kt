package com.bksd.mono.water.data

import com.bksd.mono.water.domain.EntrySource
import com.bksd.mono.water.domain.EntryStore
import com.bksd.mono.water.domain.RefreshReminders
import com.bksd.mono.water.domain.WaterPrefs
import com.bksd.notifications.NotificationActionHandler
import kotlinx.coroutines.flow.first

class ReminderActionHandler(
    private val entryStore: EntryStore,
    private val prefs: WaterPrefs,
    private val refreshReminders: RefreshReminders,
) : NotificationActionHandler {
    override suspend fun onAction(
        notificationId: String,
        actionId: String,
    ) {
        if (actionId != REMINDER_ACTION_ADD) return
        entryStore.add(prefs.selectedAmountMl.first(), EntrySource.Reminder)
        refreshReminders()
    }
}
