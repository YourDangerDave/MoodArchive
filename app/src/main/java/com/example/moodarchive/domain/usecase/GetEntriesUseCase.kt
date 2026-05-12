package com.example.moodarchive.domain.usecase

import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.repository.EntryRepository
import kotlinx.coroutines.flow.Flow

class GetEntriesUseCase(private val entryRepository: EntryRepository) {
    operator fun invoke(): Flow<List<EntryEntity>> = entryRepository.getAllEntries()
}