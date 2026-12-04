package com.bksd.mono.water.data

import com.bksd.mono.water.resources.Res
import com.bksd.mono.water.resources.reminder_add
import com.bksd.mono.water.resources.reminder_later
import com.bksd.mono.water.resources.reminder_title_1
import com.bksd.mono.water.resources.reminder_title_2
import com.bksd.mono.water.resources.reminder_title_3
import com.bksd.mono.water.resources.reminder_title_4
import org.jetbrains.compose.resources.getString

interface ReminderTexts {
    suspend fun title(index: Int): String

    suspend fun addAction(amountMl: Int): String

    suspend fun laterAction(): String
}

class ResourceReminderTexts : ReminderTexts {
    private val titles =
        listOf(
            Res.string.reminder_title_1,
            Res.string.reminder_title_2,
            Res.string.reminder_title_3,
            Res.string.reminder_title_4,
        )

    override suspend fun title(index: Int): String = getString(titles[index.mod(titles.size)])

    override suspend fun addAction(amountMl: Int): String = getString(Res.string.reminder_add, amountMl)

    override suspend fun laterAction(): String = getString(Res.string.reminder_later)
}
