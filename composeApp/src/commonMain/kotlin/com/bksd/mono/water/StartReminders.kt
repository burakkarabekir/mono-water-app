package com.bksd.mono.water

import com.bksd.mono.water.data.ReminderActionHandler
import com.bksd.notifications.onNotificationAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

fun startReminders(dependencies: MonoWaterDependencies) {
    onNotificationAction(
        ReminderActionHandler(dependencies.entryStore, dependencies.prefs, dependencies.refreshReminders),
    )
    CoroutineScope(SupervisorJob() + dependencies.dispatcherProvider.default).launch {
        dependencies.refreshReminders()
    }
}
