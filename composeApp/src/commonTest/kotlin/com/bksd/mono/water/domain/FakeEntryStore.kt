package com.bksd.mono.water.domain

import com.bksd.foundation.Outcome
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeEntryStore(
    private val today: () -> String = { "2026-12-03" },
) : EntryStore {
    data class Saved(
        val id: Long,
        val amountMl: Int,
        val source: EntrySource,
        val day: String,
    )

    private val saved = MutableStateFlow<List<Saved>>(emptyList())
    val entries: List<Saved> get() = saved.value
    var failing = false
    private var nextId = 1L
    var firstTimes: List<Long> = emptyList()

    fun seed(
        day: String,
        amountMl: Int,
    ) {
        saved.value = saved.value + Saved(nextId++, amountMl, EntrySource.Tap, day)
    }

    override suspend fun add(
        amountMl: Int,
        source: EntrySource,
    ): Outcome<Long, EntryStoreFault> {
        if (failing) return Outcome.Failure(EntryStoreFault)
        val id = nextId++
        saved.value = saved.value + Saved(id, amountMl, source, today())
        return Outcome.Success(id)
    }

    override suspend fun remove(id: Long): Outcome<Unit, EntryStoreFault> {
        saved.value = saved.value.filterNot { it.id == id }
        return Outcome.Success(Unit)
    }

    override fun totalForDay(day: String): Flow<Int> =
        saved.map { all -> all.filter { it.day == day }.sumOf { it.amountMl } }

    override fun loggedDayCount(): Flow<Int> = saved.map { all -> all.map { it.day }.distinct().size }

    override suspend fun firstEntryTimes(days: Int): List<Long> = firstTimes.take(days)

    override suspend fun removeDay(day: String): Outcome<List<SavedEntry>, EntryStoreFault> {
        val removed = saved.value.filter { it.day == day }
        saved.value = saved.value.filterNot { it.day == day }
        return Outcome.Success(removed.map { SavedEntry(it.amountMl, 0L, it.day, it.source) })
    }

    override suspend fun restore(entries: List<SavedEntry>): Outcome<Unit, EntryStoreFault> {
        saved.value = saved.value + entries.map { Saved(nextId++, it.amountMl, it.source, it.day) }
        return Outcome.Success(Unit)
    }
}
