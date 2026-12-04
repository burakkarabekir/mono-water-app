package com.bksd.mono.water.data

import com.bksd.foundation.Outcome
import com.bksd.mono.water.domain.EntrySource
import com.bksd.mono.water.domain.EntryStore
import com.bksd.mono.water.domain.EntryStoreFault
import com.bksd.mono.water.domain.SavedEntry
import com.bksd.mono.water.domain.localDay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant

class RoomEntryStore(
    private val dao: EntryDao,
    private val now: () -> Instant = { Clock.System.now() },
    private val zone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) : EntryStore {
    override suspend fun add(
        amountMl: Int,
        source: EntrySource,
    ): Outcome<Long, EntryStoreFault> =
        guarded {
            val instant = now()
            dao.insert(
                EntryEntity(
                    amountMl = amountMl,
                    loggedAtMillis = instant.toEpochMilliseconds(),
                    day = localDay(instant, zone()),
                    source = source.name,
                ),
            )
        }

    override suspend fun remove(id: Long): Outcome<Unit, EntryStoreFault> = guarded { dao.deleteById(id) }

    override fun totalForDay(day: String): Flow<Int> = dao.totalForDay(day)

    override fun loggedDayCount(): Flow<Int> = dao.loggedDayCount()

    override suspend fun firstEntryTimes(days: Int): List<Long> = dao.firstEntryTimes(days)

    override suspend fun removeDay(day: String): Outcome<List<SavedEntry>, EntryStoreFault> =
        guarded {
            val removed = dao.forDay(day)
            dao.deleteDay(day)
            removed.map { entity ->
                SavedEntry(
                    amountMl = entity.amountMl,
                    loggedAtMillis = entity.loggedAtMillis,
                    day = entity.day,
                    source = EntrySource.entries.firstOrNull { it.name == entity.source } ?: EntrySource.Tap,
                )
            }
        }

    override suspend fun restore(entries: List<SavedEntry>): Outcome<Unit, EntryStoreFault> =
        guarded {
            dao.insertAll(
                entries.map { entry ->
                    EntryEntity(
                        amountMl = entry.amountMl,
                        loggedAtMillis = entry.loggedAtMillis,
                        day = entry.day,
                        source = entry.source.name,
                    )
                },
            )
        }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun <T> guarded(block: suspend () -> T): Outcome<T, EntryStoreFault> =
        try {
            Outcome.Success(block())
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            Outcome.Failure(EntryStoreFault)
        }
}
