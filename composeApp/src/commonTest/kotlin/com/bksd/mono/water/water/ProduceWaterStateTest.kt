package com.bksd.mono.water.water

import androidx.appstate.transform.testing.TransformTestScope
import androidx.appstate.transform.testing.transformTest
import androidx.compose.runtime.State
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.bksd.foundation.testing.TestDispatcherProvider
import com.bksd.mono.water.MonoWaterDependencies
import com.bksd.mono.water.domain.EntrySource
import com.bksd.mono.water.domain.FakeEntryStore
import com.bksd.mono.water.domain.FakeReminderScheduler
import com.bksd.mono.water.domain.FakeTodaySource
import com.bksd.mono.water.domain.FakeWaterPrefs
import com.bksd.mono.water.domain.RecordingWaterHaptics
import com.bksd.mono.water.domain.RefreshReminders
import com.bksd.mono.water.domain.ReminderChoice
import com.bksd.mono.water.domain.SceneProgress
import com.bksd.state.screenState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds

class ProduceWaterStateTest {
    private class Harness(
        val store: FakeEntryStore,
        val prefs: FakeWaterPrefs,
        val today: FakeTodaySource,
        val haptics: RecordingWaterHaptics,
        val reminders: FakeReminderScheduler,
        val events: MutableSharedFlow<WaterIntent>,
        val state: State<WaterUiState>,
        private val scope: TransformTestScope,
    ) {
        fun send(event: WaterIntent) {
            events.tryEmit(event)
            scope.advance()
            scope.advance()
        }

        fun pass(millis: Long) {
            scope.advanceTimeBy(millis.milliseconds)
            scope.advance()
            scope.advance()
        }
    }

    private fun TransformTestScope.harness(
        store: FakeEntryStore = FakeEntryStore(),
        prefs: FakeWaterPrefs = FakeWaterPrefs(),
        today: FakeTodaySource = FakeTodaySource(),
    ): Harness {
        val events = MutableSharedFlow<WaterIntent>(extraBufferCapacity = 64)
        val haptics = RecordingWaterHaptics()
        val reminders = FakeReminderScheduler()
        val dependencies =
            MonoWaterDependencies(
                store,
                prefs,
                today,
                haptics,
                RefreshReminders(store, prefs, reminders),
                TestDispatcherProvider(testDispatcher),
            )
        val state =
            screenState(WaterUiState(), backgroundScope, dependencies.dispatcherProvider) { previous ->
                produceWaterState(previous, dependencies, events)
            }
        advance()
        advance()
        return Harness(store, prefs, today, haptics, reminders, events, state, this)
    }

    @Test
    fun `the remembered amount is shown`() =
        transformTest {
            val harness = harness(prefs = FakeWaterPrefs(amountMl = 350))
            assertThat(harness.state.value.amountMl).isEqualTo(350)
            assertThat(harness.state.value.shownAmountMl).isEqualTo(350)
        }

    @Test
    fun `a tap saves an entry and offers undo for four seconds`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            assertThat(harness.store.entries.map { it.amountMl to it.source })
                .containsExactly(250 to EntrySource.Tap)
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.Added(250))
            harness.pass(3_990)
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.Added(250))
            harness.pass(20)
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.None)
            assertThat(harness.store.entries.size).isEqualTo(1)
        }

    @Test
    fun `undo just before the time runs out removes the entry`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            harness.pass(3_990)
            harness.send(WaterIntent.Undo)
            assertThat(harness.store.entries).isEmpty()
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.None)
        }

    @Test
    fun `undo after two logs removes only the second`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            harness.send(WaterIntent.Increase)
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            harness.send(WaterIntent.Undo)
            assertThat(harness.store.entries.map { it.amountMl }).containsExactly(250)
        }

    @Test
    fun `holding 380 ms starts a pour that counts 10 ml every 40 ms`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.pass(370)
            assertThat(harness.state.value.orbMode).isEqualTo(OrbMode.Pressed)
            harness.pass(10)
            assertThat(harness.state.value.orbMode).isEqualTo(OrbMode.Pouring)
            assertThat(harness.state.value.shownAmountMl).isEqualTo(0)
            assertThat(harness.state.value.showArrows).isFalse()
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.ReleaseToAdd)
            harness.pass(800)
            assertThat(harness.state.value.shownAmountMl).isEqualTo(200)
            harness.send(WaterIntent.Up)
            assertThat(harness.store.entries.map { it.amountMl to it.source })
                .containsExactly(200 to EntrySource.Pour)
            assertThat(harness.state.value.shownAmountMl).isEqualTo(250)
            assertThat(harness.state.value.showArrows).isTrue()
        }

    @Test
    fun `a pour stops at 500`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.pass(380)
            harness.pass(5_000)
            assertThat(harness.state.value.shownAmountMl).isEqualTo(500)
            harness.send(WaterIntent.Up)
            assertThat(harness.store.entries.map { it.amountMl }).containsExactly(500)
        }

    @Test
    fun `dragging shows release to set and remembers the amount`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Move(32f))
            assertThat(harness.state.value.orbMode).isEqualTo(OrbMode.Dragging)
            assertThat(harness.state.value.shownAmountMl).isEqualTo(350)
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.ReleaseToSet)
            harness.send(WaterIntent.Up)
            harness.pass(1)
            assertThat(harness.prefs.selectedAmountMl.value).isEqualTo(350)
            assertThat(harness.store.entries).isEmpty()
        }

    @Test
    fun `a failed save says so and offers no undo`() =
        transformTest {
            val store = FakeEntryStore().apply { failing = true }
            val harness = harness(store = store)
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.SaveFailed)
            assertThat(store.entries).isEmpty()
        }

    @Test
    fun `the hint comes and goes while idle`() =
        transformTest {
            val harness = harness()
            assertThat(harness.state.value.showHint).isTrue()
            harness.pass(HINT_VISIBLE_MILLIS)
            assertThat(harness.state.value.showHint).isFalse()
            harness.pass(HINT_HIDDEN_MILLIS)
            assertThat(harness.state.value.showHint).isTrue()
        }

    @Test
    fun `a touch hides the hint and the first log ends it for good`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            assertThat(harness.state.value.showHint).isFalse()
            harness.send(WaterIntent.Up)
            harness.pass(HINT_HIDDEN_MILLIS + HINT_VISIBLE_MILLIS)
            assertThat(harness.state.value.showHint).isFalse()
            assertThat(harness.prefs.hintSeenWrites).isEqualTo(1)
            harness.send(WaterIntent.Increase)
            assertThat(harness.prefs.hintSeenWrites).isEqualTo(1)
        }

    @Test
    fun `a pour released at nothing lets the hint return`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.pass(380)
            harness.send(WaterIntent.Up)
            assertThat(harness.store.entries).isEmpty()
            assertThat(harness.state.value.showHint).isFalse()
            harness.pass(HINT_HIDDEN_MILLIS)
            assertThat(harness.state.value.showHint).isTrue()
        }

    @Test
    fun `no hint once it has been seen`() =
        transformTest {
            val harness = harness(prefs = FakeWaterPrefs(seen = true))
            harness.pass(60_000)
            assertThat(harness.state.value.showHint).isFalse()
        }

    private fun Harness.tap() {
        send(WaterIntent.Down)
        send(WaterIntent.Up)
    }

    @Test
    fun `blur follows the total and undo restores it`() =
        transformTest {
            val harness = harness()
            assertThat(harness.state.value.scene).isEqualTo(SceneProgress(18f, 18f, null))
            harness.tap()
            harness.tap()
            harness.tap()
            assertThat(harness.state.value.scene.roomBlur).isEqualTo(11.25f)
            harness.send(WaterIntent.Undo)
            assertThat(harness.state.value.scene.roomBlur).isEqualTo(13.5f)
        }

    @Test
    fun `the counter appears with the first entry and undo hides it again`() =
        transformTest {
            val harness = harness()
            assertThat(harness.state.value.dayCount).isEqualTo(null)
            harness.tap()
            assertThat(harness.state.value.dayCount).isEqualTo(1)
            harness.send(WaterIntent.Undo)
            assertThat(harness.state.value.dayCount).isEqualTo(null)
        }

    @Test
    fun `only the first glass of a day glows`() =
        transformTest {
            val harness = harness()
            harness.tap()
            assertThat(harness.state.value.glowToken).isEqualTo(1)
            harness.tap()
            assertThat(harness.state.value.glowToken).isEqualTo(1)
        }

    @Test
    fun `two immediate taps glow once`() =
        transformTest {
            val harness = harness()
            harness.events.tryEmit(WaterIntent.Down)
            harness.events.tryEmit(WaterIntent.Up)
            harness.events.tryEmit(WaterIntent.Down)
            harness.events.tryEmit(WaterIntent.Up)
            harness.pass(1)
            assertThat(harness.store.entries.size).isEqualTo(2)
            assertThat(harness.state.value.glowToken).isEqualTo(1)
        }

    @Test
    fun `bubbles start at two litres and reach the second bottle at four`() =
        transformTest {
            val store = FakeEntryStore().apply { seed("2026-12-03", 1_500) }
            val harness = harness(store = store)
            harness.tap()
            assertThat(harness.state.value.bubbles).isEqualTo(null)
            harness.tap()
            assertThat(
                harness.state.value.bubbles
                    ?.first,
            ).isEqualTo(true)
            assertThat(
                harness.state.value.bubbles
                    ?.second,
            ).isEqualTo(false)
            val firstToken =
                harness.state.value.bubbles
                    ?.token
            harness.tap()
            assertThat(harness.state.value.scene.secondBottleBlur).isEqualTo(15.75f)
            assertThat(
                harness.state.value.bubbles
                    ?.token,
            ).isEqualTo(firstToken?.plus(1))
            store.seed("2026-12-03", 1_500)
            harness.tap()
            assertThat(
                harness.state.value.bubbles
                    ?.second,
            ).isEqualTo(true)
        }

    @Test
    fun `undo plays no bubbles and removes the second bottle`() =
        transformTest {
            val store = FakeEntryStore().apply { seed("2026-12-03", 2_000) }
            val harness = harness(store = store)
            harness.tap()
            val token =
                harness.state.value.bubbles
                    ?.token
            assertThat(harness.state.value.scene.bottleCount).isEqualTo(2)
            harness.send(WaterIntent.Undo)
            assertThat(harness.state.value.scene.bottleCount).isEqualTo(1)
            assertThat(
                harness.state.value.bubbles
                    ?.token,
            ).isEqualTo(token)
        }

    @Test
    fun `a new day starts blurred and keeps the count`() =
        transformTest {
            val store = FakeEntryStore().apply { seed("2026-12-03", 2_500) }
            val harness = harness(store = store)
            assertThat(harness.state.value.scene.bottleCount).isEqualTo(2)
            harness.today.day.value = "2026-12-04"
            harness.pass(1)
            assertThat(harness.state.value.scene).isEqualTo(SceneProgress(18f, 18f, null))
            assertThat(harness.state.value.dayCount).isEqualTo(1)
        }

    @Test
    fun `a missed day is not counted`() =
        transformTest {
            val store =
                FakeEntryStore().apply {
                    seed("2026-11-30", 250)
                    seed("2026-12-02", 250)
                }
            val harness = harness(store = store)
            assertThat(harness.state.value.dayCount).isEqualTo(2)
            harness.tap()
            assertThat(harness.state.value.dayCount).isEqualTo(3)
        }

    private fun Harness.startPour() {
        send(WaterIntent.Down)
        pass(HOLD_MILLIS)
    }

    @Test
    fun `a pour sharpens the scene and unscrews the cap`() =
        transformTest {
            val harness = harness()
            harness.startPour()
            assertThat(harness.state.value.sceneSharp).isTrue()
            assertThat(harness.state.value.capPose).isEqualTo(CapPose.Raised)
            harness.pass(CAP_LIFT_AFTER_MILLIS - 10)
            assertThat(harness.state.value.capPose).isEqualTo(CapPose.Raised)
            harness.pass(10)
            assertThat(harness.state.value.capPose).isEqualTo(CapPose.Off)
        }

    @Test
    fun `release with the cap off seats it and the scale keeps the scene sharp for two seconds`() =
        transformTest {
            val harness = harness()
            harness.startPour()
            harness.pass(1_000)
            harness.send(WaterIntent.Up)
            assertThat(harness.state.value.capPose).isEqualTo(CapPose.Raised)
            harness.pass(CAP_SEAT_AFTER_MILLIS)
            assertThat(harness.state.value.capPose).isEqualTo(CapPose.Closed)
            assertThat(harness.state.value.sceneSharp).isTrue()
            harness.pass(SCALE_PEEK_MILLIS - CAP_SEAT_AFTER_MILLIS - 10)
            assertThat(harness.state.value.sceneSharp).isTrue()
            harness.pass(20)
            assertThat(harness.state.value.sceneSharp).isFalse()
        }

    @Test
    fun `a quick release closes the cap directly`() =
        transformTest {
            val harness = harness()
            harness.startPour()
            harness.pass(200)
            harness.send(WaterIntent.Up)
            assertThat(harness.state.value.capPose).isEqualTo(CapPose.Closed)
            harness.pass(SCALE_PEEK_MILLIS - 10)
            assertThat(harness.state.value.sceneSharp).isTrue()
            harness.pass(20)
            assertThat(harness.state.value.sceneSharp).isFalse()
        }

    @Test
    fun `a cancelled quick pour blurs again 430 ms later`() =
        transformTest {
            val harness = harness()
            harness.startPour()
            harness.pass(200)
            harness.send(WaterIntent.Cancel)
            harness.pass(CAP_SHARP_AFTER_RAISED_MILLIS - 10)
            assertThat(harness.state.value.sceneSharp).isTrue()
            harness.pass(20)
            assertThat(harness.state.value.sceneSharp).isFalse()
        }

    @Test
    fun `a cancelled long pour blurs again 800 ms later`() =
        transformTest {
            val harness = harness()
            harness.startPour()
            harness.pass(1_000)
            harness.send(WaterIntent.Cancel)
            harness.pass(CAP_SHARP_AFTER_OFF_MILLIS - 10)
            assertThat(harness.state.value.sceneSharp).isTrue()
            harness.pass(20)
            assertThat(harness.state.value.sceneSharp).isFalse()
        }

    @Test
    fun `a cancelled pour closes the cap and logs nothing`() =
        transformTest {
            val harness = harness()
            harness.startPour()
            harness.pass(1_000)
            harness.send(WaterIntent.Cancel)
            harness.pass(CAP_SHARP_AFTER_OFF_MILLIS)
            assertThat(harness.state.value.capPose).isEqualTo(CapPose.Closed)
            assertThat(harness.state.value.sceneSharp).isFalse()
            assertThat(harness.store.entries).isEmpty()
        }

    @Test
    fun `with two bottles the second cap moves`() =
        transformTest {
            val store = FakeEntryStore().apply { seed("2026-12-03", 2_500) }
            val harness = harness(store = store)
            harness.startPour()
            assertThat(harness.state.value.capOnSecond).isTrue()
        }

    @Test
    fun `swiping ticks once per change of amount and never for arrows`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Move(16f))
            harness.send(WaterIntent.Move(20f))
            harness.send(WaterIntent.Move(32f))
            harness.send(WaterIntent.Move(900f))
            harness.send(WaterIntent.Move(950f))
            harness.send(WaterIntent.Up)
            assertThat(harness.haptics.calls.count { it == "step" }).isEqualTo(3)
            harness.haptics.calls.clear()
            harness.send(WaterIntent.Decrease)
            assertThat(harness.haptics.calls).isEmpty()
        }

    @Test
    fun `the first glass taps softly and later taps firmly`() =
        transformTest {
            val harness = harness()
            harness.tap()
            assertThat(harness.haptics.calls).containsExactly("firstGlass")
            harness.tap()
            assertThat(harness.haptics.calls).containsExactly("firstGlass", "logged")
        }

    @Test
    fun `a failed save gives no haptic`() =
        transformTest {
            val store = FakeEntryStore().apply { failing = true }
            val harness = harness(store = store)
            harness.tap()
            assertThat(harness.haptics.calls).isEmpty()
        }

    @Test
    fun `the hum runs while counting and a first pour ends with the soft taps`() =
        transformTest {
            val harness = harness()
            harness.startPour()
            assertThat(harness.haptics.calls).containsExactly("pourStarted")
            harness.pass(400)
            harness.send(WaterIntent.Up)
            assertThat(harness.haptics.calls).containsExactly("pourStarted", "pourStopped", "firstGlass")
        }

    @Test
    fun `the hum stops when the pour reaches 500`() =
        transformTest {
            val store = FakeEntryStore().apply { seed("2026-12-03", 250) }
            val harness = harness(store = store)
            harness.startPour()
            harness.pass(5_000)
            assertThat(harness.haptics.calls).containsExactly("pourStarted", "pourStopped")
            harness.send(WaterIntent.Up)
            assertThat(harness.haptics.calls).containsExactly("pourStarted", "pourStopped")
        }

    @Test
    fun `a cancelled pour stops the hum`() =
        transformTest {
            val harness = harness()
            harness.startPour()
            harness.send(WaterIntent.Cancel)
            assertThat(harness.haptics.calls).containsExactly("pourStarted", "pourStopped")
        }

    @Test
    fun `the reminder prompt appears after the first entry and records its day`() =
        transformTest {
            val harness = harness()
            assertThat(harness.state.value.reminderPrompt).isFalse()
            harness.tap()
            harness.pass(1)
            assertThat(harness.state.value.reminderPrompt).isTrue()
            assertThat(harness.prefs.reminderPromptSince.value).isEqualTo("2026-12-03")
        }

    @Test
    fun `tapping the bell asks for the permission and yes turns reminders on`() =
        transformTest {
            val harness = harness()
            harness.tap()
            harness.send(WaterIntent.ReminderPromptTapped)
            assertThat(harness.state.value.permissionRequestToken).isEqualTo(1)
            harness.send(WaterIntent.ReminderAnswered(granted = true))
            harness.pass(1)
            assertThat(harness.prefs.reminderChoice.value).isEqualTo(ReminderChoice.On)
            assertThat(harness.state.value.reminderPrompt).isFalse()
            assertThat(harness.reminders.planned.size).isEqualTo(9)
        }

    @Test
    fun `a refusal turns the prompt off for good and schedules nothing`() =
        transformTest {
            val harness = harness()
            harness.tap()
            harness.send(WaterIntent.ReminderAnswered(granted = false))
            harness.pass(1)
            assertThat(harness.prefs.reminderChoice.value).isEqualTo(ReminderChoice.Off)
            assertThat(harness.state.value.reminderPrompt).isFalse()
            assertThat(harness.reminders.planned).isEmpty()
        }

    @Test
    fun `the prompt stops after seven days`() =
        transformTest {
            val prefs = FakeWaterPrefs().apply { reminderPromptSince.value = "2026-11-26" }
            val store = FakeEntryStore().apply { seed("2026-11-26", 250) }
            val harness = harness(store = store, prefs = prefs)
            assertThat(harness.state.value.reminderPrompt).isFalse()
        }

    @Test
    fun `logging and undoing re-plan the reminders`() =
        transformTest {
            val prefs = FakeWaterPrefs().apply { reminderChoice.value = ReminderChoice.On }
            val harness = harness(prefs = prefs)
            val before = harness.reminders.replaceCount
            harness.tap()
            harness.pass(1)
            assertThat(harness.reminders.replaceCount).isEqualTo(before + 1)
            harness.send(WaterIntent.Undo)
            harness.pass(1)
            assertThat(harness.reminders.replaceCount).isEqualTo(before + 2)
        }

    @Test
    fun `the reset stop clears today only and undo brings it back`() =
        transformTest {
            val store =
                FakeEntryStore().apply {
                    seed("2026-12-02", 500)
                    seed("2026-12-03", 250)
                    seed("2026-12-03", 300)
                }
            val harness = harness(store = store, prefs = FakeWaterPrefs(amountMl = 300))
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Move(-900f))
            assertThat(harness.state.value.atReset).isTrue()
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.ReleaseThenReset)
            harness.send(WaterIntent.Up)
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.TapToReset)
            harness.pass(1)
            assertThat(harness.prefs.selectedAmountMl.value).isEqualTo(300)
            harness.tap()
            harness.pass(1)
            assertThat(store.entries.map { it.day }).containsExactly("2026-12-02")
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.DayReset)
            assertThat(harness.state.value.atReset).isFalse()
            assertThat(harness.state.value.amountMl).isEqualTo(300)
            assertThat(harness.state.value.scene.roomBlur).isEqualTo(18f)
            harness.send(WaterIntent.Undo)
            harness.pass(1)
            assertThat(store.entries.filter { it.day == "2026-12-03" }.sumOf { it.amountMl }).isEqualTo(550)
            assertThat(harness.state.value.feedback).isEqualTo(WaterFeedback.None)
        }

    @Test
    fun `no reset stop on a day with nothing logged`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Move(-900f))
            assertThat(harness.state.value.atReset).isFalse()
            assertThat(harness.state.value.amountMl).isEqualTo(50)
        }

    @Test
    fun `holding at the reset stop pours and resets nothing`() =
        transformTest {
            val store = FakeEntryStore().apply { seed("2026-12-03", 250) }
            val harness = harness(store = store)
            harness.send(WaterIntent.Decrease)
            harness.send(WaterIntent.Decrease)
            harness.send(WaterIntent.Decrease)
            harness.send(WaterIntent.Decrease)
            harness.send(WaterIntent.Decrease)
            assertThat(harness.state.value.atReset).isTrue()
            harness.startPour()
            harness.pass(400)
            harness.send(WaterIntent.Up)
            assertThat(store.entries.size).isEqualTo(2)
        }

    @Test
    fun `swiping down step by step to reset still returns to the usual amount`() =
        transformTest {
            val store = FakeEntryStore().apply { seed("2026-12-03", 250) }
            val harness = harness(store = store, prefs = FakeWaterPrefs(amountMl = 250))
            harness.send(WaterIntent.Down)
            listOf(-16f, -32f, -48f, -64f, -80f).forEach { harness.send(WaterIntent.Move(it)) }
            assertThat(harness.state.value.atReset).isTrue()
            harness.send(WaterIntent.Up)
            harness.pass(1)
            harness.tap()
            harness.pass(1)
            assertThat(harness.state.value.amountMl).isEqualTo(250)
            assertThat(harness.prefs.selectedAmountMl.value).isEqualTo(250)
        }

    @Test
    fun `holding the bottle shows the scale and sharpens the scene until release`() =
        transformTest {
            val harness = harness()
            assertThat(harness.state.value.scaleVisible).isFalse()
            harness.send(WaterIntent.BottlePressed)
            assertThat(harness.state.value.scaleVisible).isTrue()
            assertThat(harness.state.value.sceneSharp).isTrue()
            harness.pass(10_000)
            assertThat(harness.state.value.scaleVisible).isTrue()
            harness.send(WaterIntent.BottleReleased)
            assertThat(harness.state.value.scaleVisible).isFalse()
            assertThat(harness.state.value.sceneSharp).isFalse()
        }

    @Test
    fun `an add shows the scale with the new total for two seconds`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            assertThat(harness.state.value.scaleVisible).isTrue()
            assertThat(harness.state.value.totalMl).isEqualTo(250)
            harness.pass(1_990)
            assertThat(harness.state.value.scaleVisible).isTrue()
            harness.pass(20)
            assertThat(harness.state.value.scaleVisible).isFalse()
        }

    @Test
    fun `a second add restarts the two seconds`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            harness.pass(1_000)
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            harness.pass(1_500)
            assertThat(harness.state.value.scaleVisible).isTrue()
            harness.pass(600)
            assertThat(harness.state.value.scaleVisible).isFalse()
        }

    @Test
    fun `undo does not show the scale`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            harness.pass(2_100)
            harness.send(WaterIntent.Undo)
            assertThat(harness.state.value.totalMl).isEqualTo(0)
            assertThat(harness.state.value.scaleVisible).isFalse()
        }

    @Test
    fun `activating the bottle shows the scale for two seconds`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.BottleActivated)
            assertThat(harness.state.value.scaleVisible).isTrue()
            harness.pass(2_010)
            assertThat(harness.state.value.scaleVisible).isFalse()
        }

    @Test
    fun `arrows and released drags slosh the orb's water and taps do not`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            assertThat(harness.state.value.sloshToken).isEqualTo(0)
            harness.send(WaterIntent.Increase)
            assertThat(harness.state.value.sloshToken).isEqualTo(1)
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Move(32f))
            harness.send(WaterIntent.Up)
            assertThat(harness.state.value.sloshToken).isEqualTo(2)
        }

    @Test
    fun `the bottle previews a pour and sinks back when it is cancelled`() =
        transformTest {
            val harness = harness()
            harness.send(WaterIntent.Down)
            harness.send(WaterIntent.Up)
            assertThat(harness.state.value.fillMl).isEqualTo(250)
            harness.startPour()
            harness.pass(400)
            val poured = harness.state.value.shownAmountMl
            assertThat(harness.state.value.fillMl).isEqualTo(250 + poured)
            harness.send(WaterIntent.Cancel)
            assertThat(harness.state.value.fillMl).isEqualTo(250)
        }
}
