package com.bksd.mono.water.domain

import kotlinx.coroutines.flow.Flow

interface WaterPrefs {
    val selectedAmountMl: Flow<Int>
    val hintSeen: Flow<Boolean>
    val reminderChoice: Flow<ReminderChoice>
    val reminderPromptSince: Flow<String?>

    suspend fun setSelectedAmountMl(amountMl: Int)

    suspend fun setHintSeen()

    suspend fun setReminderChoice(choice: ReminderChoice)

    suspend fun setReminderPromptSince(day: String)
}
