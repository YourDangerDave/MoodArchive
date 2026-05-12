package com.example.moodarchive.domain.usecase

import android.content.Context
import com.example.moodarchive.data.repository.EntryRepository
import com.example.moodarchive.data.repository.ShareRepository
import java.io.File

class SyncEntriesUseCase(
    private val context: Context,
    private val entryRepository: EntryRepository
) {
    suspend fun createSyncPackage(): File {
        val unsynced = entryRepository.getUnsyncedEntries()
        val shareRepository = ShareRepository(context, entryRepository.entryDao)
        return shareRepository.createResponsePackage(unsynced.map { it.id })
    }
}