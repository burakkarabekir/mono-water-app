package com.bksd.mono.water.water

import androidx.compose.runtime.Stable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

@Stable
class ReminderPermissionAnswers {
    private val flow = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)

    val answers: Flow<Boolean> get() = flow

    fun answer(granted: Boolean) {
        flow.tryEmit(granted)
    }
}
