package com.bksd.mono.water

import android.content.Context
import com.bksd.haptics.haptics
import com.bksd.mono.water.data.BksdWaterHaptics
import com.bksd.mono.water.data.ClockTodaySource
import com.bksd.mono.water.data.DataStoreWaterPrefs
import com.bksd.mono.water.data.MonoWaterDatabaseConstructor
import com.bksd.mono.water.data.NotifierReminderScheduler
import com.bksd.mono.water.data.ResourceReminderTexts
import com.bksd.mono.water.data.RoomEntryStore
import com.bksd.mono.water.domain.RefreshReminders
import com.bksd.notifications.NotificationChannelSpec
import com.bksd.notifications.notifier
import com.bksd.store.db.roomDatabaseBuilder
import com.bksd.store.prefs.preferencesStore

fun monoWaterDependencies(
    context: Context,
    notificationIcon: Int,
    reminderChannelName: String,
): MonoWaterDependencies {
    val database =
        roomDatabaseBuilder(context, DATABASE_NAME, MonoWaterDatabaseConstructor::initialize).build()
    val entryStore = RoomEntryStore(database.entries())
    val prefs = DataStoreWaterPrefs(preferencesStore(context, PREFS_NAME))
    val notifier =
        notifier(context, NotificationChannelSpec(REMINDER_CHANNEL_ID, reminderChannelName), notificationIcon)
    return MonoWaterDependencies(
        entryStore = entryStore,
        todaySource = ClockTodaySource(),
        haptics = BksdWaterHaptics(haptics(context)),
        refreshReminders =
            RefreshReminders(entryStore, prefs, NotifierReminderScheduler(notifier, ResourceReminderTexts())),
        prefs = prefs,
    )
}

private const val DATABASE_NAME = "monowater.db"
private const val PREFS_NAME = "water"
private const val REMINDER_CHANNEL_ID = "reminders"
