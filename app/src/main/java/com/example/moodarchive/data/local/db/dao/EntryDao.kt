package com.example.moodarchive.data.local.db.dao

import androidx.room.*
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.model.Emotion
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {
    @Query("SELECT * FROM entries WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun getAllEntries(): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries WHERE id = :id AND deletedAt IS NULL")
    suspend fun getEntryById(id: String): EntryEntity?

    @Query("SELECT * FROM entries WHERE deletedAt IS NULL AND (title LIKE '%' || :query || '%' OR text LIKE '%' || :query || '%')")
    fun searchEntries(query: String): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries WHERE deletedAt IS NULL AND emotion = :emotion")
    fun getEntriesByEmotion(emotion: Emotion): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries WHERE deletedAt IS NULL AND createdAt >= :startOfDay AND createdAt <= :endOfDay")
    fun getEntriesByDate(startOfDay: Long, endOfDay: Long): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries WHERE deletedAt IS NULL AND createdAt >= :monthStart AND createdAt <= :monthEnd")
    fun getEntriesByMonth(monthStart: Long, monthEnd: Long): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries WHERE isSynced = 0 AND deletedAt IS NULL")
    suspend fun getUnsyncedEntries(): List<EntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: EntryEntity)

    @Update
    suspend fun updateEntry(entry: EntryEntity)

    @Query("UPDATE entries SET deletedAt = :deletedAt, updatedAt = :updatedAt, syncVersion = syncVersion + 1 WHERE id = :id")
    suspend fun softDeleteEntry(id: String, deletedAt: Long = System.currentTimeMillis(), updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun hardDeleteEntry(id: String)

    @Query("SELECT * FROM entries WHERE deletedAt IS NULL")
    suspend fun getAllEntriesRaw(): List<EntryEntity>
}