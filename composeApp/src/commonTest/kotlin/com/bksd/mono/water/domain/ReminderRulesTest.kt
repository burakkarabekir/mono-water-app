package com.bksd.mono.water.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.time.Instant

class ReminderRulesTest {
    private val zone = TimeZone.of("Europe/Istanbul")

    private fun at(text: String): Long = Instant.parse(text).toEpochMilliseconds()

    private fun days(times: List<Instant>): List<String> = times.map { localDay(it, zone) }

    @Test
    fun `the usual time is the median first glass`() {
        val times =
            listOf(
                at("2026-12-01T05:10:00Z"),
                at("2026-11-30T05:20:00Z"),
                at("2026-11-29T05:30:00Z"),
                at("2026-11-28T06:00:00Z"),
                at("2026-11-27T08:00:00Z"),
            )
        assertThat(usualFirstGlassMinute(times, zone)).isEqualTo(8 * 60 + 30)
    }

    @Test
    fun `an even number of days takes the middle of the two`() {
        val times =
            listOf(
                at("2026-12-01T05:00:00Z"),
                at("2026-11-30T06:00:00Z"),
                at("2026-11-29T07:00:00Z"),
                at("2026-11-28T08:00:00Z"),
            )
        assertThat(usualFirstGlassMinute(times, zone)).isEqualTo(9 * 60 + 30)
    }

    @Test
    fun `little history falls back to ten o clock`() {
        assertThat(usualFirstGlassMinute(listOf(at("2026-12-01T05:00:00Z"), at("2026-11-30T05:00:00Z")), zone))
            .isEqualTo(600)
        assertThat(usualFirstGlassMinute(emptyList(), zone)).isEqualTo(600)
    }

    @Test
    fun `the chain starts today when the time is still ahead and thins out`() {
        val times = reminderTimes(Instant.parse("2026-12-03T04:00:00Z"), zone, usualMinute = 510, loggedToday = false)
        assertThat(days(times)).containsExactly(
            "2026-12-03",
            "2026-12-04",
            "2026-12-05",
            "2026-12-08",
            "2026-12-11",
            "2026-12-14",
            "2026-12-21",
            "2026-12-28",
            "2027-01-04",
        )
        assertThat(times.first()).isEqualTo(Instant.parse("2026-12-03T05:30:00Z"))
        assertThat(days(times).distinct()).hasSize(9)
    }

    @Test
    fun `the chain starts tomorrow once today is logged or the time has passed`() {
        val logged = reminderTimes(Instant.parse("2026-12-03T04:00:00Z"), zone, usualMinute = 510, loggedToday = true)
        assertThat(days(logged).first()).isEqualTo("2026-12-04")
        val passed = reminderTimes(Instant.parse("2026-12-03T09:00:00Z"), zone, usualMinute = 510, loggedToday = false)
        assertThat(days(passed).first()).isEqualTo("2026-12-04")
    }

    @Test
    fun `the prompt shows only while unanswered with an entry and within seven days`() {
        assertThat(reminderPromptVisible(ReminderChoice.Unanswered, 1, null, "2026-12-03")).isTrue()
        assertThat(reminderPromptVisible(ReminderChoice.Unanswered, 0, null, "2026-12-03")).isFalse()
        assertThat(reminderPromptVisible(ReminderChoice.On, 3, "2026-12-01", "2026-12-03")).isFalse()
        assertThat(reminderPromptVisible(ReminderChoice.Off, 3, "2026-12-01", "2026-12-03")).isFalse()
        assertThat(reminderPromptVisible(ReminderChoice.Unanswered, 3, "2026-12-01", "2026-12-07")).isTrue()
        assertThat(reminderPromptVisible(ReminderChoice.Unanswered, 3, "2026-12-01", "2026-12-08")).isFalse()
    }

    private fun refresh(
        store: FakeEntryStore,
        prefs: FakeWaterPrefs,
        scheduler: FakeReminderScheduler,
    ) = RefreshReminders(store, prefs, scheduler, now = { Instant.parse("2026-12-03T04:00:00Z") }, zone = { zone })

    @Test
    fun `reminders off keep nothing scheduled`() =
        runTest {
            val scheduler = FakeReminderScheduler()
            refresh(FakeEntryStore(), FakeWaterPrefs(), scheduler)()
            assertThat(scheduler.planned).isEmpty()
            assertThat(scheduler.cancelCount).isEqualTo(1)
        }

    @Test
    fun `reminders on plan the chain with the usual amount`() =
        runTest {
            val scheduler = FakeReminderScheduler()
            val prefs = FakeWaterPrefs(amountMl = 300).apply { reminderChoice.value = ReminderChoice.On }
            refresh(FakeEntryStore(), prefs, scheduler)()
            assertThat(scheduler.planned).hasSize(9)
            assertThat(scheduler.planned.first().amountMl).isEqualTo(300)
            assertThat(localDay(scheduler.planned.first().at, zone)).isEqualTo("2026-12-03")
        }

    @Test
    fun `a day already logged gets no reminder`() =
        runTest {
            val scheduler = FakeReminderScheduler()
            val prefs = FakeWaterPrefs().apply { reminderChoice.value = ReminderChoice.On }
            val store = FakeEntryStore().apply { seed("2026-12-03", 250) }
            refresh(store, prefs, scheduler)()
            assertThat(localDay(scheduler.planned.first().at, zone)).isEqualTo("2026-12-04")
        }
}
