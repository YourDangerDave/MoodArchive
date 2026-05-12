package com.example.moodarchive.domain.usecase

import com.example.moodarchive.data.repository.EntryRepository
import com.example.moodarchive.data.repository.MediaRepository
import com.example.moodarchive.data.repository.ShareRepository
import java.io.File

class ImportSharedPackageUseCase(
    private val shareRepository: ShareRepository,
    private val entryRepository: EntryRepository,
    private val mediaRepository: MediaRepository
) {
    suspend operator fun invoke(file: File, password: String): ShareRepository.ImportResult {
        return shareRepository.importSharedPackage(file, password)
    }
}