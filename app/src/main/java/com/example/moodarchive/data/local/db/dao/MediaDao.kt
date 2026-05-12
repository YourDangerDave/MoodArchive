package com.example.moodarchive.data.local.db.dao

import androidx.room.*
import com.example.moodarchive.data.local.db.entity.MediaEntity

@Dao
interface MediaDao {
    @Query("SELECT * FROM media WHERE entryId = :entryId")
    suspend fun getMediaByEntryId(entryId: String): List<MediaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaEntity)

    @Query("DELETE FROM media WHERE id = :id")
    suspend fun deleteMediaById(id: String)

    @Query("DELETE FROM media WHERE entryId = :entryId")
    suspend fun deleteMediaByEntryId(entryId: String)
}