package com.bksd.mono.water.water

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.bksd.mono.water.domain.EntrySource
import kotlin.test.Test

class OrbReducerTest {
    private fun run(
        vararg events: WaterIntent,
        start: Int = 250,
    ): Pair<OrbGesture, List<OrbEffect>> {
        var gesture: OrbGesture = OrbGesture.Idle
        var amount = start
        val effects = mutableListOf<OrbEffect>()
        events.forEach { event ->
            val step = reduceOrb(gesture, event, amount)
            gesture = step.gesture
            step.effects.forEach { effect ->
                if (effect is OrbEffect.SetAmount) amount = effect.amountMl
                effects += effect
            }
        }
        return gesture to effects
    }

    @Test
    fun `a tap logs the selected amount`() {
        val (gesture, effects) = run(WaterIntent.Down, WaterIntent.Up)
        assertThat(gesture).isEqualTo(OrbGesture.Idle)
        assertThat(effects).containsExactly(OrbEffect.Log(250, EntrySource.Tap), OrbEffect.MarkHintSeen)
    }

    @Test
    fun `a small movement is still a tap`() {
        val (_, effects) = run(WaterIntent.Down, WaterIntent.Move(7.9f), WaterIntent.Up)
        assertThat(effects).containsExactly(OrbEffect.Log(250, EntrySource.Tap), OrbEffect.MarkHintSeen)
    }

    @Test
    fun `dragging up 32 adds two steps and logs nothing`() {
        val (gesture, effects) = run(WaterIntent.Down, WaterIntent.Move(32f), WaterIntent.Up)
        assertThat(gesture).isEqualTo(OrbGesture.Idle)
        assertThat(effects).containsExactly(OrbEffect.SetAmount(350), OrbEffect.MarkHintSeen, OrbEffect.Slosh)
    }

    @Test
    fun `dragging is measured from where the touch began`() {
        val (_, effects) = run(WaterIntent.Down, WaterIntent.Move(16f), WaterIntent.Move(48f), WaterIntent.Move(-16f))
        assertThat(effects).containsExactly(
            OrbEffect.SetAmount(300),
            OrbEffect.SetAmount(400),
            OrbEffect.SetAmount(200),
        )
    }

    @Test
    fun `dragging stops at the limits`() {
        val (_, down) = run(WaterIntent.Down, WaterIntent.Move(-900f))
        assertThat(down).containsExactly(OrbEffect.SetAmount(50))
        val (_, up) = run(WaterIntent.Down, WaterIntent.Move(900f))
        assertThat(up).containsExactly(OrbEffect.SetAmount(500))
    }

    @Test
    fun `a drag never becomes a pour`() {
        val (gesture, _) = run(WaterIntent.Down, WaterIntent.Move(20f), WaterIntent.HoldElapsed)
        assertThat(gesture).isEqualTo(OrbGesture.Dragging(250))
    }

    @Test
    fun `holding pours and release logs the poured amount`() {
        val ticks = Array(20) { WaterIntent.PourTick }
        val (gesture, effects) = run(WaterIntent.Down, WaterIntent.HoldElapsed, *ticks, WaterIntent.Up)
        assertThat(gesture).isEqualTo(OrbGesture.Idle)
        assertThat(
            effects,
        ).containsExactly(OrbEffect.Log(200, EntrySource.Pour), OrbEffect.MarkHintSeen, OrbEffect.Slosh)
    }

    @Test
    fun `a pour stops at 500`() {
        val ticks = Array(80) { WaterIntent.PourTick }
        val (gesture, _) = run(WaterIntent.Down, WaterIntent.HoldElapsed, *ticks)
        assertThat(gesture).isEqualTo(OrbGesture.Pouring(500))
    }

    @Test
    fun `a pour ignores movement`() {
        val (gesture, effects) =
            run(
                WaterIntent.Down,
                WaterIntent.HoldElapsed,
                WaterIntent.PourTick,
                WaterIntent.Move(64f),
            )
        assertThat(gesture).isEqualTo(OrbGesture.Pouring(10))
        assertThat(effects).isEmpty()
    }

    @Test
    fun `a pour released at nothing logs nothing and leaves the hint`() {
        val (gesture, effects) = run(WaterIntent.Down, WaterIntent.HoldElapsed, WaterIntent.Up)
        assertThat(gesture).isEqualTo(OrbGesture.Idle)
        assertThat(effects).containsExactly(OrbEffect.Slosh)
    }

    @Test
    fun `a cancelled touch logs nothing`() {
        val (gesture, effects) =
            run(
                WaterIntent.Down,
                WaterIntent.HoldElapsed,
                WaterIntent.PourTick,
                WaterIntent.Cancel,
            )
        assertThat(gesture).isEqualTo(OrbGesture.Idle)
        assertThat(effects).isEmpty()
    }

    @Test
    fun `arrows step the amount within the range`() {
        assertThat(run(WaterIntent.Increase).second)
            .containsExactly(OrbEffect.SetAmount(300), OrbEffect.MarkHintSeen, OrbEffect.Slosh)
        assertThat(run(WaterIntent.Decrease).second)
            .containsExactly(OrbEffect.SetAmount(200), OrbEffect.MarkHintSeen, OrbEffect.Slosh)
        assertThat(run(WaterIntent.Increase, start = 500).second)
            .containsExactly(OrbEffect.SetAmount(500), OrbEffect.MarkHintSeen, OrbEffect.Slosh)
        assertThat(run(WaterIntent.Decrease, start = 50).second)
            .containsExactly(OrbEffect.SetAmount(50), OrbEffect.MarkHintSeen, OrbEffect.Slosh)
    }

    @Test
    fun `accessibility activation logs like a tap`() {
        assertThat(run(WaterIntent.Activate).second)
            .containsExactly(OrbEffect.Log(250, EntrySource.Tap), OrbEffect.MarkHintSeen)
    }

    @Test
    fun `undo asks for the last entry to be removed`() {
        assertThat(run(WaterIntent.Undo).second).containsExactly(OrbEffect.Undo)
    }

    @Test
    fun `with entries today a drag can reach the reset stop and a tap there resets`() {
        val drag = reduceOrb(OrbGesture.Pressed(250), WaterIntent.Move(-900f), 250, canReset = true)
        assertThat(drag.effects).containsExactly(OrbEffect.SetAmount(0))
        val tap = reduceOrb(OrbGesture.Pressed(0), WaterIntent.Up, 0, canReset = true)
        assertThat(tap.effects).containsExactly(OrbEffect.ResetDay)
        assertThat(reduceOrb(OrbGesture.Idle, WaterIntent.Activate, 0, canReset = true).effects)
            .containsExactly(OrbEffect.ResetDay)
    }

    @Test
    fun `without entries the lowest stop stays 50`() {
        val drag = reduceOrb(OrbGesture.Pressed(250), WaterIntent.Move(-900f), 250, canReset = false)
        assertThat(drag.effects).containsExactly(OrbEffect.SetAmount(50))
    }

    @Test
    fun `the down arrow reaches the reset stop only with entries`() {
        assertThat(reduceOrb(OrbGesture.Idle, WaterIntent.Decrease, 50, canReset = true).effects)
            .containsExactly(OrbEffect.SetAmount(0), OrbEffect.MarkHintSeen, OrbEffect.Slosh)
        assertThat(reduceOrb(OrbGesture.Idle, WaterIntent.Decrease, 50, canReset = false).effects)
            .containsExactly(OrbEffect.SetAmount(50), OrbEffect.MarkHintSeen, OrbEffect.Slosh)
    }

    @Test
    fun `bottle events never change the orb gesture`() {
        val pressed = OrbGesture.Pressed(250)
        assertThat(reduceOrb(pressed, WaterIntent.BottlePressed, 250))
            .isEqualTo(OrbStep(pressed, listOf(OrbEffect.HoldScale(true))))
        assertThat(reduceOrb(OrbGesture.Idle, WaterIntent.BottleReleased, 250))
            .isEqualTo(OrbStep(OrbGesture.Idle, listOf(OrbEffect.HoldScale(false))))
        assertThat(reduceOrb(OrbGesture.Idle, WaterIntent.BottleActivated, 250))
            .isEqualTo(OrbStep(OrbGesture.Idle, listOf(OrbEffect.PeekScale)))
    }

    @Test
    fun `a tap that adds does not slosh`() {
        val (_, effects) = run(WaterIntent.Down, WaterIntent.Up)
        assertThat(effects.contains(OrbEffect.Slosh)).isEqualTo(false)
    }
}
