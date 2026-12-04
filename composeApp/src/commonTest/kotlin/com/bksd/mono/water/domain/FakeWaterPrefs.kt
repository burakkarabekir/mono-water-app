package com.bksd.mono.water.domain

import kotlinx.coroutines.flow.MutableStateFlow

class FakeWaterPrefs(
    amountMl: Int = DEFAULT_AMOUNT_ML,
    seen: Boolean = false,
) : WaterPrefs {
    override val selectedAmountMl = MutableStateFlow(amountMl)
    override val hintSeen = MutableStateFlow(seen)
    override val reminderChoice = MutableStateFlow(ReminderChoice.Unanswered)
    override val reminderPromptSince = MutableStateFlow<String?>(null)
    var hintSeenWrites = 0

    override suspend fun setSelectedAmountMl(amountMl: Int) {
        selectedAmountMl.value = amountMl
    }

    override suspend fun setHintSeen() {
        hintSeenWrites++
        hintSeen.value = true
    }

    override suspend fun setReminderChoice(choice: ReminderChoice) {
        reminderChoice.value = choice
    }

    override suspend fun setReminderPromptSince(day: String) {
        reminderPromptSince.value = day
    }
}
