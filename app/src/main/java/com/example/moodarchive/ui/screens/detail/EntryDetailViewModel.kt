package com.example.moodarchive.ui.screens.detail

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.local.db.entity.MediaEntity
import com.example.moodarchive.data.local.db.entity.MediaType
import com.example.moodarchive.data.model.Emotion
import com.example.moodarchive.data.repository.EntryRepository
import com.example.moodarchive.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class EntryDetailViewModel(
    private val entryId: String,
    private val entryRepository: EntryRepository,
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _entry = MutableStateFlow<EntryEntity?>(null)
    val entry: StateFlow<EntryEntity?> = _entry.asStateFlow()

    private val _mediaList = MutableStateFlow<List<MediaEntity>>(emptyList())
    val mediaList: StateFlow<List<MediaEntity>> = _mediaList.asStateFlow()

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()

    private var currentMediaIds = mutableListOf<String>()

    init {
        loadEntry()
    }

    private fun loadEntry() {
        viewModelScope.launch {
            val e = entryRepository.getEntryById(entryId)
            _entry.value = e
            if (e != null) {
                currentMediaIds = e.mediaIds.toMutableList()
                _mediaList.value = entryRepository.getMediaForEntry(entryId)
            }
        }
    }

    fun startEditing() {
        _isEditing.value = true
    }

    fun cancelEditing() {
        _isEditing.value = false
        loadEntry()
    }

    fun saveChanges(title: String, text: String, emotion: Emotion, date: Long) {
        viewModelScope.launch {
            val currentEntry = _entry.value ?: return@launch

            val updatedEntry = currentEntry.copy(
                title = title.take(50),
                text = text.take(3000),
                emotion = emotion,
                createdAt = date,
                updatedAt = System.currentTimeMillis(),
                mediaIds = currentMediaIds.toList(),
                syncVersion = currentEntry.syncVersion + 1
            )

            entryRepository.updateEntry(updatedEntry)
            _entry.value = updatedEntry
            _mediaList.value = entryRepository.getMediaForEntry(entryId)
            _isEditing.value = false
        }
    }

    fun addPhoto(uri: Uri) {
        viewModelScope.launch {
            val file = mediaRepository.saveImageFromUri(uri) ?: return@launch
            val media = MediaEntity(
                id = java.util.UUID.randomUUID().toString(),
                entryId = entryId,
                type = MediaType.PHOTO,
                localPath = file.absolutePath,
                fileName = file.name,
                sizeBytes = file.length()
            )
            entryRepository.addMediaEntity(media)
            currentMediaIds.add(media.id)
            _mediaList.value = _mediaList.value + media
        }
    }

    fun addAudio(f: File) {
        val file = mediaRepository.saveAudioFile(f)
        val media = MediaEntity(
            id = java.util.UUID.randomUUID().toString(),
            entryId = entryId,
            type = MediaType.AUDIO,
            localPath = file.absolutePath,
            fileName = file.name,
            sizeBytes = file.length()
        )
        entryRepository.addMediaEntity(media)
        currentMediaIds.add(media.id)
        _mediaList.value = _mediaList.value + media
    }

    fun addFile(uri: Uri) {
        viewModelScope.launch {
            val file = mediaRepository.saveFileFromUri(uri) ?: return@launch
            val media = MediaEntity(
                id = java.util.UUID.randomUUID().toString(),
                entryId = entryId,
                type = MediaType.FILE,
                localPath = file.absolutePath,
                fileName = file.name,
                sizeBytes = file.length()
            )
            entryRepository.addMediaEntity(media)
            currentMediaIds.add(media.id)
            _mediaList.value = _mediaList.value + media
        }
    }

    fun removeMedia(mediaId: String) {
        entryRepository.deleteMediaById(mediaId)
        currentMediaIds.remove(mediaId)
        _mediaList.value = _mediaList.value.filter { it.id != mediaId }
    }

    fun deleteEntry() {
        viewModelScope.launch {
            entryRepository.deleteEntry(entryId)
        }
    }
}