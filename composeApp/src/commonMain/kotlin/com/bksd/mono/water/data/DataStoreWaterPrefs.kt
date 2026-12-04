package com.bksd.mono.water.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bksd.mono.water.domain.DEFAULT_AMOUNT_ML
import com.bksd.mono.water.domain.ReminderChoice
import com.bksd.mono.water.domain.WaterPrefs
import com.bksd.mono.water.domain.coerceAmount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreWaterPrefs(
    private val store: DataStore<Preferences>,
) : WaterPrefs {
    override val selectedAmountMl: Flow<Int> =
        store.data.map { preferences -> coerceAmount(preferences[SelectedAmount] ?: DEFAULT_AMOUNT_ML) }

    override val hintSeen: Flow<Boolean> = store.data.map { preferences -> preferences[HintSeen] ?: false }

    override val reminderChoice: Flow<ReminderChoice> =
        store.data.map { preferences ->
            ReminderChoice.entries.firstOrNull { it.name == preferences[Choice] } ?: ReminderChoice.Unanswered
        }

    override val reminderPromptSince: Flow<String?> = store.data.map { preferences -> preferences[PromptSince] }

    override suspend fun setReminderChoice(choice: ReminderChoice) {
        store.edit { preferences -> preferences[Choice] = choice.name }
    }

    override suspend fun setReminderPromptSince(day: String) {
        store.edit { preferences -> preferences[PromptSince] = day }
    }

    override suspend fun setSelectedAmountMl(amountMl: Int) {
        store.edit { preferences -> preferences[SelectedAmount] = coerceAmount(amountMl) }
    }

    override suspend fun setHintSeen() {
        store.edit { preferences -> preferences[HintSeen] = true }
    }

    private companion object {
        val SelectedAmount = intPreferencesKey("selected_amount_ml")
        val HintSeen = booleanPreferencesKey("hint_seen")
        val Choice = stringPreferencesKey("reminder_choice")
        val PromptSince = stringPreferencesKey("reminder_prompt_since")
    }
}
