package com.example.moodarchive.domain.model

import com.example.moodarchive.data.model.Emotion

data class Entry(
    val id: String,
    val title: String,
    val text: String,
    val emotion: Emotion,
    val createdAt: Long,
    val updatedAt: Long,
    val latitude: Double?,
    val longitude: Double?,
    val mediaFiles: List<MediaFile>
)

data class MediaFile(
    val id: String,
    val type: MediaType,
    val localPath: String,
    val fileName: String,
    val sizeBytes: Long,
    val durationMs: Long
)

enum class MediaType {
    PHOTO, VIDEO, AUDIO, FILE
}