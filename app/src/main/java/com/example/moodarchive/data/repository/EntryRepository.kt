package com.example.moodarchive.data.repository

import com.example.moodarchive.data.local.db.dao.EntryDao
import com.example.moodarchive.data.local.db.dao.MediaDao
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.local.db.entity.MediaEntity
import com.example.moodarchive.data.model.Emotion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking

class EntryRepository(
    val entryDao: EntryDao,       // <-- val вместо private val
    private val mediaDao: MediaDao
) {
    fun getAllEntries(): Flow<List<EntryEntity>> = entryDao.getAllEntries()
    suspend fun getEntryById(id: String): EntryEntity? = entryDao.getEntryById(id)
    fun searchEntries(query: String): Flow<List<EntryEntity>> = entryDao.searchEntries(query)
    fun getEntriesByEmotion(emotion: Emotion): Flow<List<EntryEntity>> = entryDao.getEntriesByEmotion(emotion)
    fun getEntriesByDate(start: Long, end: Long): Flow<List<EntryEntity>> = entryDao.getEntriesByDate(start, end)
    fun getEntriesByMonth(start: Long, end: Long): Flow<List<EntryEntity>> = entryDao.getEntriesByMonth(start, end)
    suspend fun getUnsyncedEntries(): List<EntryEntity> = entryDao.getUnsyncedEntries()

    suspend fun addEntry(entry: EntryEntity, mediaList: List<MediaEntity>) {
        entryDao.insertEntry(entry)
        mediaList.forEach { mediaDao.insertMedia(it) }
    }

    suspend fun updateEntry(entry: EntryEntity) {
        entryDao.updateEntry(entry.copy(updatedAt = System.currentTimeMillis(), syncVersion = entry.syncVersion + 1))
    }

    suspend fun deleteEntry(entryId: String) {
        entryDao.softDeleteEntry(entryId)
    }

    suspend fun getMediaForEntry(entryId: String): List<MediaEntity> {
        return mediaDao.getMediaByEntryId(entryId)
    }

    fun addMediaEntity(media: MediaEntity) {
        runBlocking { mediaDao.insertMedia(media) }
    }

    fun deleteMediaById(mediaId: String) {
        runBlocking { mediaDao.deleteMediaById(mediaId) }
    }
}