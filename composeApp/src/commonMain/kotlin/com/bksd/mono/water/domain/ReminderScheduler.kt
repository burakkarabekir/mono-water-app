package com.bksd.mono.water.domain

interface ReminderScheduler {
    suspend fun replaceAll(reminders: List<PlannedReminder>)

    suspend fun cancelAll()
}
