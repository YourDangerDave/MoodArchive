package com.example.moodarchive.domain.usecase

import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.model.Emotion
import com.example.moodarchive.data.repository.EntryRepository
import kotlinx.coroutines.flow.Flow

class SearchEntriesUseCase(private val entryRepository: EntryRepository) {
    fun searchByQuery(query: String): Flow<List<EntryEntity>> =
        entryRepository.searchEntries(query)

    fun searchByEmotion(emotion: Emotion): Flow<List<EntryEntity>> =
        entryRepository.getEntriesByEmotion(emotion)

    fun searchByDate(startOfDay: Long, endOfDay: Long): Flow<List<EntryEntity>> =
        entryRepository.getEntriesByDate(startOfDay, endOfDay)
}