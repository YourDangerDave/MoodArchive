package com.example.moodarchive.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media")
data class MediaEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val entryId: String,
    val type: MediaType,
    val localPath: String,
    val fileName: String,
    val sizeBytes: Long,
    val durationMs: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class MediaType {
    PHOTO, VIDEO, AUDIO, FILE
}