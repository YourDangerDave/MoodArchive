package com.example.moodarchive.ui.screens.create

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.local.db.entity.MediaEntity
import com.example.moodarchive.data.local.db.entity.MediaType
import com.example.moodarchive.data.model.Emotion
import com.example.moodarchive.domain.usecase.AddEntryUseCase
import com.example.moodarchive.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class CreateEntryViewModel(
    private val addEntryUseCase: AddEntryUseCase,
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _mediaEntities = MutableStateFlow<List<MediaEntity>>(emptyList())
    val mediaEntities: StateFlow<List<MediaEntity>> = _mediaEntities.asStateFlow()

    fun addPhoto(uri: Uri) {
        viewModelScope.launch {
            val savedFile = mediaRepository.saveImageFromUri(uri)
            savedFile?.let { file ->
                val media = MediaEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    entryId = "",
                    type = MediaType.PHOTO,
                    localPath = file.absolutePath,
                    fileName = file.name,
                    sizeBytes = file.length()
                )
                _mediaEntities.value = _mediaEntities.value + media
            }
        }
    }

    fun addAudio(file: File) {
        val savedFile = mediaRepository.saveAudioFile(file)
        val media = MediaEntity(
            id = java.util.UUID.randomUUID().toString(),
            entryId = "",
            type = MediaType.AUDIO,
            localPath = savedFile.absolutePath,
            fileName = savedFile.name,
            sizeBytes = savedFile.length()
        )
        _mediaEntities.value = _mediaEntities.value + media
    }

    fun addFile(uri: Uri) {
        viewModelScope.launch {
            val savedFile = mediaRepository.saveFileFromUri(uri)
            savedFile?.let { file ->
                val media = MediaEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    entryId = "",
                    type = MediaType.FILE,
                    localPath = file.absolutePath,
                    fileName = file.name,
                    sizeBytes = file.length()
                )
                _mediaEntities.value = _mediaEntities.value + media
            }
        }
    }

    fun removeMedia(mediaId: String) {
        val toRemove = _mediaEntities.value.find { it.id == mediaId }
        toRemove?.let { media ->
            val file = File(media.localPath)
            if (file.exists()) file.delete()
        }
        _mediaEntities.value = _mediaEntities.value.filter { it.id != mediaId }
    }

    fun saveEntry(title: String, text: String, emotion: Emotion, date: Long) {
        viewModelScope.launch {
            val entryId = java.util.UUID.randomUUID().toString()
            val entry = EntryEntity(
                id = entryId,
                title = title.take(50),
                text = text.take(3000),
                emotion = emotion,
                createdAt = date,
                mediaIds = _mediaEntities.value.map { it.id }
            )
            val mediaList = _mediaEntities.value.map { it.copy(entryId = entryId) }
            addEntryUseCase(entry, mediaList)
        }
    }
}