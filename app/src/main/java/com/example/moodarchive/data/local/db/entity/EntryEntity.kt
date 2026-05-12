package com.example.moodarchive.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.moodarchive.data.local.db.converter.Converters
import com.example.moodarchive.data.model.Emotion

@Entity(tableName = "entries")
@TypeConverters(Converters::class)
data class EntryEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "",
    val text: String = "",
    val emotion: Emotion = Emotion.NEUTRAL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val mediaIds: List<String> = emptyList(),
    val syncVersion: Int = 0,
    val isSynced: Boolean = true,
    val lastModifiedBy: String = "local_user",
    val deletedAt: Long? = null
)