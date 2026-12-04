package com.bksd.mono.water.domain

class FakeReminderScheduler : ReminderScheduler {
    var planned: List<PlannedReminder> = emptyList()
    var replaceCount = 0
    var cancelCount = 0

    override suspend fun replaceAll(reminders: List<PlannedReminder>) {
        replaceCount++
        planned = reminders
    }

    override suspend fun cancelAll() {
        cancelCount++
        planned = emptyList()
    }
}
