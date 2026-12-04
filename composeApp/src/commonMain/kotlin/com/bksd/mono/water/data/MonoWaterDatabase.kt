package com.bksd.mono.water.data

import androidx.room3.ColumnInfo
import androidx.room3.ConstructedBy
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "entries", indices = [Index("day")])
data class EntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "amount_ml") val amountMl: Int,
    @ColumnInfo(name = "logged_at") val loggedAtMillis: Long,
    val day: String,
    val source: String,
)

@Dao
interface EntryDao {
    @Insert
    suspend fun insert(entry: EntryEntity): Long

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COALESCE(SUM(amount_ml), 0) FROM entries WHERE day = :day")
    fun totalForDay(day: String): Flow<Int>

    @Query("SELECT COUNT(DISTINCT day) FROM entries")
    fun loggedDayCount(): Flow<Int>

    @Query("SELECT MIN(logged_at) FROM entries GROUP BY day ORDER BY day DESC LIMIT :days")
    suspend fun firstEntryTimes(days: Int): List<Long>

    @Query("SELECT * FROM entries WHERE day = :day ORDER BY logged_at")
    suspend fun forDay(day: String): List<EntryEntity>

    @Query("DELETE FROM entries WHERE day = :day")
    suspend fun deleteDay(day: String)

    @Insert
    suspend fun insertAll(entries: List<EntryEntity>)

    @Query("SELECT * FROM entries ORDER BY logged_at")
    suspend fun all(): List<EntryEntity>
}

@Database(entities = [EntryEntity::class], version = 1)
@ConstructedBy(MonoWaterDatabaseConstructor::class)
abstract class MonoWaterDatabase : RoomDatabase() {
    abstract fun entries(): EntryDao
}

@Suppress("KotlinNoActualForExpect")
expect object MonoWaterDatabaseConstructor : RoomDatabaseConstructor<MonoWaterDatabase> {
    override fun initialize(): MonoWaterDatabase
}
