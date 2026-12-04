package com.bksd.mono.water.water

import com.bksd.mono.water.domain.AMOUNT_STEP_ML
import com.bksd.mono.water.domain.EntrySource
import com.bksd.mono.water.domain.MAX_AMOUNT_ML
import com.bksd.mono.water.domain.MIN_AMOUNT_ML
import com.bksd.mono.water.domain.RESET_STOP_ML
import kotlin.math.abs
import kotlin.math.floor

const val HOLD_MILLIS = 380L
const val POUR_TICK_MILLIS = 40L
const val POUR_TICK_ML = 10
const val DRAG_SLOP_DP = 8f
const val DRAG_STEP_DP = 16f
const val CAP_LIFT_AFTER_MILLIS = 430L
const val CAP_SEAT_AFTER_MILLIS = 370L
const val CAP_SHARP_AFTER_OFF_MILLIS = 800L
const val CAP_SHARP_AFTER_RAISED_MILLIS = 430L

sealed interface OrbEffect {
    data class SetAmount(
        val amountMl: Int,
    ) : OrbEffect

    data class Log(
        val amountMl: Int,
        val source: EntrySource,
    ) : OrbEffect

    data object MarkHintSeen : OrbEffect

    data object Undo : OrbEffect

    data object RefreshDay : OrbEffect

    data object ResetDay : OrbEffect

    data object AskReminderPermission : OrbEffect

    data class HoldScale(
        val held: Boolean,
    ) : OrbEffect

    data object PeekScale : OrbEffect

    data object Slosh : OrbEffect

    data class AnswerReminder(
        val granted: Boolean,
    ) : OrbEffect
}

data class OrbStep(
    val gesture: OrbGesture,
    val effects: List<OrbEffect> = emptyList(),
)

fun reduceOrb(
    gesture: OrbGesture,
    event: WaterIntent,
    selectedAmountMl: Int,
    canReset: Boolean = false,
): OrbStep =
    when (event) {
        WaterIntent.Down -> {
            if (gesture is OrbGesture.Idle) OrbStep(OrbGesture.Pressed(selectedAmountMl)) else OrbStep(gesture)
        }

        is WaterIntent.Move -> {
            onMove(gesture, event.upwardDp, canReset)
        }

        WaterIntent.HoldElapsed -> {
            if (gesture is OrbGesture.Pressed) OrbStep(OrbGesture.Pouring(0)) else OrbStep(gesture)
        }

        WaterIntent.PourTick -> {
            if (gesture is OrbGesture.Pouring) {
                OrbStep(OrbGesture.Pouring((gesture.amountMl + POUR_TICK_ML).coerceAtMost(MAX_AMOUNT_ML)))
            } else {
                OrbStep(gesture)
            }
        }

        WaterIntent.Up -> {
            onUp(gesture, selectedAmountMl)
        }

        WaterIntent.Cancel -> {
            OrbStep(OrbGesture.Idle)
        }

        WaterIntent.Increase -> {
            onArrow(gesture, selectedAmountMl + AMOUNT_STEP_ML, canReset)
        }

        WaterIntent.Decrease -> {
            onArrow(gesture, selectedAmountMl - AMOUNT_STEP_ML, canReset)
        }

        WaterIntent.Activate -> {
            if (gesture is OrbGesture.Idle) OrbStep(gesture, tapEffects(selectedAmountMl)) else OrbStep(gesture)
        }

        WaterIntent.Undo -> {
            OrbStep(gesture, listOf(OrbEffect.Undo))
        }

        WaterIntent.Resumed -> {
            OrbStep(gesture, listOf(OrbEffect.RefreshDay))
        }

        WaterIntent.ReminderPromptTapped -> {
            OrbStep(gesture, listOf(OrbEffect.AskReminderPermission))
        }

        is WaterIntent.ReminderAnswered -> {
            OrbStep(gesture, listOf(OrbEffect.AnswerReminder(event.granted)))
        }

        WaterIntent.BottlePressed -> {
            OrbStep(gesture, listOf(OrbEffect.HoldScale(true)))
        }

        WaterIntent.BottleReleased -> {
            OrbStep(gesture, listOf(OrbEffect.HoldScale(false)))
        }

        WaterIntent.BottleActivated -> {
            OrbStep(gesture, listOf(OrbEffect.PeekScale))
        }
    }

private fun tapEffects(selectedAmountMl: Int): List<OrbEffect> =
    if (selectedAmountMl == RESET_STOP_ML) {
        listOf(OrbEffect.ResetDay)
    } else {
        listOf(OrbEffect.Log(selectedAmountMl, EntrySource.Tap), OrbEffect.MarkHintSeen)
    }

private fun lowestAmount(canReset: Boolean): Int = if (canReset) RESET_STOP_ML else MIN_AMOUNT_ML

private fun onMove(
    gesture: OrbGesture,
    upwardDp: Float,
    canReset: Boolean,
): OrbStep =
    when (gesture) {
        is OrbGesture.Pressed -> {
            if (abs(upwardDp) < DRAG_SLOP_DP) {
                OrbStep(gesture)
            } else {
                OrbStep(
                    OrbGesture.Dragging(gesture.startAmountMl),
                    listOf(OrbEffect.SetAmount(draggedAmount(gesture.startAmountMl, upwardDp, canReset))),
                )
            }
        }

        is OrbGesture.Dragging -> {
            OrbStep(gesture, listOf(OrbEffect.SetAmount(draggedAmount(gesture.startAmountMl, upwardDp, canReset))))
        }

        else -> {
            OrbStep(gesture)
        }
    }

private fun onUp(
    gesture: OrbGesture,
    selectedAmountMl: Int,
): OrbStep =
    when (gesture) {
        is OrbGesture.Pressed -> {
            OrbStep(OrbGesture.Idle, tapEffects(selectedAmountMl))
        }

        is OrbGesture.Dragging -> {
            OrbStep(OrbGesture.Idle, listOf(OrbEffect.MarkHintSeen, OrbEffect.Slosh))
        }

        is OrbGesture.Pouring -> {
            if (gesture.amountMl > 0) {
                OrbStep(
                    OrbGesture.Idle,
                    listOf(OrbEffect.Log(gesture.amountMl, EntrySource.Pour), OrbEffect.MarkHintSeen, OrbEffect.Slosh),
                )
            } else {
                OrbStep(OrbGesture.Idle, listOf(OrbEffect.Slosh))
            }
        }

        OrbGesture.Idle -> {
            OrbStep(gesture)
        }
    }

private fun onArrow(
    gesture: OrbGesture,
    targetMl: Int,
    canReset: Boolean,
): OrbStep =
    if (gesture is OrbGesture.Idle) {
        OrbStep(
            gesture,
            listOf(
                OrbEffect.SetAmount(targetMl.coerceIn(lowestAmount(canReset), MAX_AMOUNT_ML)),
                OrbEffect.MarkHintSeen,
                OrbEffect.Slosh,
            ),
        )
    } else {
        OrbStep(gesture)
    }

private fun draggedAmount(
    startAmountMl: Int,
    upwardDp: Float,
    canReset: Boolean,
): Int {
    val steps = floor(upwardDp / DRAG_STEP_DP + 0.5f).toInt()
    return (startAmountMl + steps * AMOUNT_STEP_ML).coerceIn(lowestAmount(canReset), MAX_AMOUNT_ML)
}
