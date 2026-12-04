package com.bksd.mono.water.data

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.bksd.foundation.Outcome
import com.bksd.mono.water.domain.EntrySource
import com.bksd.mono.water.domain.ReminderChoice
import com.bksd.store.db.roomDatabaseBuilder
import com.bksd.store.prefs.preferencesStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import okio.Path.Companion.toPath
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.Test
import kotlin.time.Instant

class StorageDeviceTest {
    private fun tempPath(extension: String): String = NSTemporaryDirectory() + NSUUID().UUIDString + extension

    private fun database(path: String): MonoWaterDatabase =
        roomDatabaseBuilder(path, MonoWaterDatabaseConstructor::initialize).build()

    private fun store(database: MonoWaterDatabase) =
        RoomEntryStore(
            dao = database.entries(),
            now = { Instant.parse("2026-12-03T21:30:00Z") },
            zone = { TimeZone.of("Europe/Istanbul") },
        )

    @Test
    fun `an entry is saved with its amount time day and source`() =
        runTest {
            val database = database(tempPath(".db"))
            val outcome = store(database).add(250, EntrySource.Tap)
            assertThat(outcome).isInstanceOf(Outcome.Success::class)
            val saved = database.entries().all().single()
            assertThat(saved.amountMl).isEqualTo(250)
            assertThat(saved.day).isEqualTo("2026-12-04")
            assertThat(saved.source).isEqualTo("Tap")
            assertThat(saved.loggedAtMillis).isEqualTo(Instant.parse("2026-12-03T21:30:00Z").toEpochMilliseconds())
            database.close()
        }

    @Test
    fun `removing deletes only that entry`() =
        runTest {
            val database = database(tempPath(".db"))
            val entries = store(database)
            val first = (entries.add(250, EntrySource.Tap) as Outcome.Success).value
            entries.add(120, EntrySource.Pour)
            entries.remove(first)
            assertThat(database.entries().all().map { it.amountMl }).containsExactly(120)
            database.close()
        }

    @Test
    fun `entries survive reopening the database`() =
        runTest {
            val path = tempPath(".db")
            val first = database(path)
            store(first).add(300, EntrySource.Tap)
            first.close()
            val reopened = database(path)
            assertThat(reopened.entries().all().map { it.amountMl }).containsExactly(300)
            reopened.close()
        }

    @Test
    fun `an empty database has no entries`() =
        runTest {
            val database = database(tempPath(".db"))
            assertThat(database.entries().all()).isEmpty()
            database.close()
        }

    @Test
    fun `preferences default then remember amount and hint`() =
        runTest {
            val prefs = DataStoreWaterPrefs(preferencesStore(tempPath(".preferences_pb").toPath()))
            assertThat(prefs.selectedAmountMl.first()).isEqualTo(250)
            assertThat(prefs.hintSeen.first()).isEqualTo(false)
            prefs.setSelectedAmountMl(275)
            prefs.setHintSeen()
            assertThat(prefs.selectedAmountMl.first()).isEqualTo(300)
            assertThat(prefs.hintSeen.first()).isTrue()
        }

    @Test
    fun `totals and day counts follow inserts and deletes`() =
        runTest {
            val database = database(tempPath(".db"))
            val dao = database.entries()
            dao.insert(EntryEntity(amountMl = 250, loggedAtMillis = 1, day = "2026-11-30", source = "Tap"))
            dao.insert(EntryEntity(amountMl = 300, loggedAtMillis = 2, day = "2026-12-02", source = "Tap"))
            val third = dao.insert(EntryEntity(amountMl = 200, loggedAtMillis = 3, day = "2026-12-02", source = "Pour"))
            val entries = RoomEntryStore(dao)
            assertThat(entries.totalForDay("2026-12-02").first()).isEqualTo(500)
            assertThat(entries.totalForDay("2026-12-01").first()).isEqualTo(0)
            assertThat(entries.loggedDayCount().first()).isEqualTo(2)
            entries.remove(third)
            assertThat(entries.totalForDay("2026-12-02").first()).isEqualTo(300)
            dao.deleteById(1)
            assertThat(entries.loggedDayCount().first()).isEqualTo(1)
            database.close()
        }

    @Test
    fun `first entry times are one per logged day with the newest first`() =
        runTest {
            val database = database(tempPath(".db"))
            val dao = database.entries()
            dao.insert(EntryEntity(amountMl = 250, loggedAtMillis = 100, day = "2026-11-30", source = "Tap"))
            dao.insert(EntryEntity(amountMl = 250, loggedAtMillis = 50, day = "2026-11-30", source = "Tap"))
            dao.insert(EntryEntity(amountMl = 250, loggedAtMillis = 900, day = "2026-12-02", source = "Tap"))
            assertThat(RoomEntryStore(dao).firstEntryTimes(14)).containsExactly(900L, 50L)
            assertThat(RoomEntryStore(dao).firstEntryTimes(1)).containsExactly(900L)
            database.close()
        }

    @Test
    fun `reminder preferences default and persist`() =
        runTest {
            val prefs = DataStoreWaterPrefs(preferencesStore(tempPath(".preferences_pb").toPath()))
            assertThat(prefs.reminderChoice.first()).isEqualTo(ReminderChoice.Unanswered)
            assertThat(prefs.reminderPromptSince.first()).isEqualTo(null)
            prefs.setReminderChoice(ReminderChoice.On)
            prefs.setReminderPromptSince("2026-12-03")
            assertThat(prefs.reminderChoice.first()).isEqualTo(ReminderChoice.On)
            assertThat(prefs.reminderPromptSince.first()).isEqualTo("2026-12-03")
        }

    @Test
    fun `removing a day returns its entries and restore puts them back`() =
        runTest {
            val database = database(tempPath(".db"))
            val dao = database.entries()
            dao.insert(EntryEntity(amountMl = 250, loggedAtMillis = 10, day = "2026-12-02", source = "Tap"))
            dao.insert(EntryEntity(amountMl = 300, loggedAtMillis = 20, day = "2026-12-03", source = "Pour"))
            dao.insert(EntryEntity(amountMl = 200, loggedAtMillis = 30, day = "2026-12-03", source = "Tap"))
            val entries = RoomEntryStore(dao)
            val removed = (entries.removeDay("2026-12-03") as Outcome.Success).value
            assertThat(removed.map { it.amountMl to it.loggedAtMillis }).containsExactly(300 to 20L, 200 to 30L)
            assertThat(dao.all().map { it.day }).containsExactly("2026-12-02")
            entries.restore(removed)
            assertThat(dao.all().map { it.loggedAtMillis }).containsExactly(10L, 20L, 30L)
            assertThat(dao.all().map { it.source }).containsExactly("Tap", "Pour", "Tap")
            database.close()
        }
}
