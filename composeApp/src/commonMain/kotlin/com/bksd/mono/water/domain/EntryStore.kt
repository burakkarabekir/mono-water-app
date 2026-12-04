package com.bksd.mono.water.domain

import com.bksd.foundation.Fault
import com.bksd.foundation.Outcome
import kotlinx.coroutines.flow.Flow

data object EntryStoreFault : Fault

data class SavedEntry(
    val amountMl: Int,
    val loggedAtMillis: Long,
    val day: String,
    val source: EntrySource,
)

interface EntryStore {
    suspend fun add(
        amountMl: Int,
        source: EntrySource,
    ): Outcome<Long, EntryStoreFault>

    suspend fun remove(id: Long): Outcome<Unit, EntryStoreFault>

    fun totalForDay(day: String): Flow<Int>

    fun loggedDayCount(): Flow<Int>

    suspend fun firstEntryTimes(days: Int): List<Long>

    suspend fun removeDay(day: String): Outcome<List<SavedEntry>, EntryStoreFault>

    suspend fun restore(entries: List<SavedEntry>): Outcome<Unit, EntryStoreFault>
}
