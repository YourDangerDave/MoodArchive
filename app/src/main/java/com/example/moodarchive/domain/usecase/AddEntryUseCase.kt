package com.example.moodarchive.domain.usecase

import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.local.db.entity.MediaEntity
import com.example.moodarchive.data.repository.EntryRepository

class AddEntryUseCase(
    private val repo: EntryRepository
) {
    suspend operator fun invoke(entry: EntryEntity, media: List<MediaEntity>) {
        repo.addEntry(entry, media)
    }
}