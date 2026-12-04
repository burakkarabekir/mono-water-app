package com.bksd.mono.water.water

sealed interface WaterIntent {
    data object Down : WaterIntent

    data class Move(
        val upwardDp: Float,
    ) : WaterIntent

    data object Up : WaterIntent

    data object Cancel : WaterIntent

    data object Increase : WaterIntent

    data object Decrease : WaterIntent

    data object Activate : WaterIntent

    data object Undo : WaterIntent

    data object Resumed : WaterIntent

    data object ReminderPromptTapped : WaterIntent

    data class ReminderAnswered(
        val granted: Boolean,
    ) : WaterIntent

    data object BottlePressed : WaterIntent

    data object BottleReleased : WaterIntent

    data object BottleActivated : WaterIntent

    data object HoldElapsed : WaterIntent

    data object PourTick : WaterIntent
}
