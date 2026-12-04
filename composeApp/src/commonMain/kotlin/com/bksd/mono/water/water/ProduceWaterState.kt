package com.bksd.mono.water.water

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.bksd.foundation.Outcome
import com.bksd.mono.water.MonoWaterDependencies
import com.bksd.mono.water.domain.EntrySource
import com.bksd.mono.water.domain.MAX_AMOUNT_ML
import com.bksd.mono.water.domain.MIN_AMOUNT_ML
import com.bksd.mono.water.domain.RESET_STOP_ML
import com.bksd.mono.water.domain.ReminderChoice
import com.bksd.mono.water.domain.SavedEntry
import com.bksd.mono.water.domain.bubblingBottles
import com.bksd.mono.water.domain.reminderPromptVisible
import com.bksd.mono.water.domain.sceneFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

const val FEEDBACK_MILLIS = 4_000L
const val HINT_VISIBLE_MILLIS = 6_000L
const val HINT_HIDDEN_MILLIS = 14_000L
const val SCALE_PEEK_MILLIS = 2_000L

private sealed interface LoggedFeedback {
    data object None : LoggedFeedback

    data class Added(
        val amountMl: Int,
        val entryId: Long,
        val token: Int,
    ) : LoggedFeedback

    data class Failed(
        val token: Int,
    ) : LoggedFeedback

    data class Reset(
        val entries: List<SavedEntry>,
        val token: Int,
    ) : LoggedFeedback
}

@Composable
fun produceWaterState(
    previous: WaterUiState,
    dependencies: MonoWaterDependencies,
    events: Flow<WaterIntent>,
): WaterUiState {
    val scope = rememberCoroutineScope()
    var amount by remember { mutableIntStateOf(previous.amountMl) }
    var amountLoaded by remember { mutableStateOf(false) }
    var lastAmount by remember { mutableIntStateOf(previous.amountMl.coerceAtLeast(MIN_AMOUNT_ML)) }
    var hintSeen by remember { mutableStateOf<Boolean?>(null) }
    var gesture by remember { mutableStateOf<OrbGesture>(OrbGesture.Idle) }
    var logged by remember { mutableStateOf<LoggedFeedback>(LoggedFeedback.None) }
    var tokens by remember { mutableIntStateOf(0) }
    var hintVisible by remember { mutableStateOf(false) }
    var touched by remember { mutableStateOf(false) }
    var dayEpoch by remember { mutableIntStateOf(0) }
    var inFlightMl by remember { mutableIntStateOf(0) }
    var glowToken by remember { mutableIntStateOf(previous.glowToken) }
    var bubbles by remember { mutableStateOf(previous.bubbles) }
    var capPose by remember { mutableStateOf(CapPose.Closed) }
    var capOpen by remember { mutableStateOf(false) }
    var capOnSecond by remember { mutableStateOf(false) }
    var bottleHeld by remember { mutableStateOf(false) }
    var peekToken by remember { mutableIntStateOf(0) }
    var peeking by remember { mutableStateOf(false) }
    var sloshToken by remember { mutableIntStateOf(previous.sloshToken) }
    val haptics = dependencies.haptics
    var permissionToken by remember { mutableIntStateOf(previous.permissionRequestToken) }
    val reminderChoice by produceState<ReminderChoice?>(initialValue = null, dependencies) {
        dependencies.prefs.reminderChoice.collect { value = it }
    }
    val promptSince by produceState<String?>(initialValue = null, dependencies) {
        dependencies.prefs.reminderPromptSince.collect { value = it }
    }

    fun refreshReminders() {
        scope.launch { dependencies.refreshReminders() }
    }

    val today by produceState<String?>(initialValue = null, dependencies, dayEpoch) {
        dependencies.todaySource.today().collect { value = it }
    }
    val totalMl by produceState(initialValue = 0, dependencies, today) {
        val day = today
        if (day == null) value = 0 else dependencies.entryStore.totalForDay(day).collect { value = it }
    }
    val loggedDays by produceState(initialValue = 0, dependencies) {
        dependencies.entryStore.loggedDayCount().collect { value = it }
    }

    fun apply(effect: OrbEffect) {
        when (effect) {
            is OrbEffect.SetAmount -> {
                if (gesture is OrbGesture.Dragging && effect.amountMl != amount) haptics.step()
                amount = effect.amountMl
            }

            OrbEffect.MarkHintSeen -> {
                if (hintSeen != true) {
                    hintSeen = true
                    scope.launch { dependencies.prefs.setHintSeen() }
                }
            }

            is OrbEffect.Log -> {
                val before = totalMl + inFlightMl
                inFlightMl += effect.amountMl
                scope.launch {
                    val token = ++tokens
                    val outcome = dependencies.entryStore.add(effect.amountMl, effect.source)
                    inFlightMl -= effect.amountMl
                    logged =
                        when (outcome) {
                            is Outcome.Success -> {
                                when {
                                    before == 0 -> launch { haptics.firstGlass() }
                                    effect.source == EntrySource.Tap -> haptics.logged()
                                }
                                if (before == 0) glowToken++
                                val bottles = bubblingBottles(before + effect.amountMl)
                                if (bottles.any) bubbles = BubbleBurst(token, bottles.first, bottles.second)
                                refreshReminders()
                                peekToken++
                                LoggedFeedback.Added(effect.amountMl, outcome.value, token)
                            }

                            is Outcome.Failure -> {
                                LoggedFeedback.Failed(token)
                            }
                        }
                }
            }

            OrbEffect.RefreshDay -> {
                dayEpoch++
                refreshReminders()
            }

            OrbEffect.AskReminderPermission -> {
                permissionToken++
            }

            is OrbEffect.HoldScale -> {
                bottleHeld = effect.held
            }

            OrbEffect.PeekScale -> {
                peekToken++
            }

            OrbEffect.Slosh -> {
                sloshToken++
            }

            is OrbEffect.AnswerReminder -> {
                scope.launch {
                    dependencies.prefs.setReminderChoice(
                        if (effect.granted) ReminderChoice.On else ReminderChoice.Off,
                    )
                    dependencies.refreshReminders()
                }
            }

            OrbEffect.ResetDay -> {
                val day = today
                if (day != null) {
                    amount = lastAmount
                    scope.launch {
                        val token = ++tokens
                        val outcome = dependencies.entryStore.removeDay(day)
                        if (outcome is Outcome.Success) logged = LoggedFeedback.Reset(outcome.value, token)
                        dependencies.refreshReminders()
                    }
                }
            }

            OrbEffect.Undo -> {
                val current = logged
                if (current is LoggedFeedback.Reset) {
                    logged = LoggedFeedback.None
                    scope.launch {
                        dependencies.entryStore.restore(current.entries)
                        dependencies.refreshReminders()
                    }
                }
                if (current is LoggedFeedback.Added) {
                    logged = LoggedFeedback.None
                    scope.launch {
                        dependencies.entryStore.remove(current.entryId)
                        dependencies.refreshReminders()
                    }
                }
            }
        }
    }

    fun dispatch(event: WaterIntent) {
        val wasCounting = gesture.isCounting()
        val step = reduceOrb(gesture, event, amount, canReset = totalMl > 0)
        gesture = step.gesture
        val nowCounting = gesture.isCounting()
        if (nowCounting && !wasCounting) haptics.pourStarted()
        if (wasCounting && !nowCounting) haptics.pourStopped()
        step.effects.forEach(::apply)
    }

    LaunchedEffect(dependencies) {
        amount = dependencies.prefs.selectedAmountMl.first()
        lastAmount = amount
        amountLoaded = true
        hintSeen = dependencies.prefs.hintSeen.first()
    }
    LaunchedEffect(events) { events.collect(::dispatch) }

    val idle = gesture is OrbGesture.Idle
    val pressed = gesture is OrbGesture.Pressed
    val pouring = gesture is OrbGesture.Pouring

    LaunchedEffect(pressed) {
        if (pressed) {
            delay(HOLD_MILLIS.milliseconds)
            dispatch(WaterIntent.HoldElapsed)
        }
    }
    LaunchedEffect(pouring) {
        while (pouring && (gesture as? OrbGesture.Pouring)?.amountMl != MAX_AMOUNT_ML) {
            delay(POUR_TICK_MILLIS.milliseconds)
            dispatch(WaterIntent.PourTick)
        }
    }
    DisposableEffect(haptics) {
        onDispose { if (gesture.isCounting()) haptics.pourStopped() }
    }
    LaunchedEffect(pouring) {
        if (pouring) {
            capOnSecond = sceneFor(totalMl).bottleCount == 2
            capOpen = true
            capPose = CapPose.Raised
            delay(CAP_LIFT_AFTER_MILLIS.milliseconds)
            capPose = CapPose.Off
        } else if (capOpen) {
            if (capPose == CapPose.Off) {
                capPose = CapPose.Raised
                delay(CAP_SEAT_AFTER_MILLIS.milliseconds)
                capPose = CapPose.Closed
                delay((CAP_SHARP_AFTER_OFF_MILLIS - CAP_SEAT_AFTER_MILLIS).milliseconds)
            } else {
                capPose = CapPose.Closed
                delay(CAP_SHARP_AFTER_RAISED_MILLIS.milliseconds)
            }
            capOpen = false
        }
    }
    val day = today
    val choice = reminderChoice
    val reminderPrompt = day != null && choice != null && reminderPromptVisible(choice, loggedDays, promptSince, day)
    LaunchedEffect(reminderPrompt, promptSince, day) {
        if (reminderPrompt && promptSince == null && day != null) dependencies.prefs.setReminderPromptSince(day)
    }
    LaunchedEffect(amount, idle, amountLoaded) {
        if (idle && amount > RESET_STOP_ML) lastAmount = amount
        if (idle && amountLoaded && amount > RESET_STOP_ML) dependencies.prefs.setSelectedAmountMl(amount)
    }
    LaunchedEffect(totalMl, amount, idle) {
        if (idle && amount == RESET_STOP_ML && totalMl == 0 && inFlightMl == 0) amount = lastAmount
    }
    LaunchedEffect(peekToken) {
        if (peekToken > 0) {
            peeking = true
            delay(SCALE_PEEK_MILLIS.milliseconds)
            peeking = false
        }
    }
    LaunchedEffect(logged) {
        if (logged != LoggedFeedback.None) {
            delay(FEEDBACK_MILLIS.milliseconds)
            logged = LoggedFeedback.None
        }
    }
    LaunchedEffect(hintSeen, idle) {
        if (hintSeen == false && idle) {
            if (touched) delay(HINT_HIDDEN_MILLIS.milliseconds)
            while (true) {
                hintVisible = true
                delay(HINT_VISIBLE_MILLIS.milliseconds)
                hintVisible = false
                delay(HINT_HIDDEN_MILLIS.milliseconds)
            }
        } else {
            hintVisible = false
            if (!idle) touched = true
        }
    }

    val current = gesture
    val scaleVisible = bottleHeld || peeking
    return WaterUiState(
        amountMl = amount,
        shownAmountMl = if (current is OrbGesture.Pouring) current.amountMl else amount,
        orbMode =
            when (current) {
                OrbGesture.Idle -> OrbMode.Rest
                is OrbGesture.Pressed -> OrbMode.Pressed
                is OrbGesture.Dragging -> OrbMode.Dragging
                is OrbGesture.Pouring -> OrbMode.Pouring
            },
        showArrows = !pouring,
        atReset = !pouring && amount == RESET_STOP_ML,
        dayCount = loggedDays.takeIf { it > 0 },
        showHint = hintVisible && idle && hintSeen == false,
        scene = sceneFor(totalMl),
        glowToken = glowToken,
        bubbles = bubbles,
        capPose = capPose,
        capOnSecond = capOnSecond,
        sceneSharp = pouring || capOpen || scaleVisible,
        totalMl = totalMl,
        scaleVisible = scaleVisible,
        sloshToken = sloshToken,
        fillMl = totalMl + inFlightMl + ((current as? OrbGesture.Pouring)?.amountMl ?: 0),
        reminderPrompt = reminderPrompt,
        permissionRequestToken = permissionToken,
        feedback =
            when {
                current is OrbGesture.Pouring -> WaterFeedback.ReleaseToAdd
                current is OrbGesture.Dragging && amount == RESET_STOP_ML -> WaterFeedback.ReleaseThenReset
                current is OrbGesture.Dragging -> WaterFeedback.ReleaseToSet
                logged != LoggedFeedback.None -> logged.toFeedback()
                amount == RESET_STOP_ML -> WaterFeedback.TapToReset
                else -> WaterFeedback.None
            },
    )
}

private fun LoggedFeedback.toFeedback(): WaterFeedback =
    when (this) {
        LoggedFeedback.None -> WaterFeedback.None
        is LoggedFeedback.Added -> WaterFeedback.Added(amountMl)
        is LoggedFeedback.Failed -> WaterFeedback.SaveFailed
        is LoggedFeedback.Reset -> WaterFeedback.DayReset
    }

private fun OrbGesture.isCounting(): Boolean = this is OrbGesture.Pouring && amountMl < MAX_AMOUNT_ML
