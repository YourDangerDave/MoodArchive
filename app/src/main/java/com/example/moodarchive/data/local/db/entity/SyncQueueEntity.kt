package com.example.moodarchive.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val entryId: String,
    val action: SyncAction,
    val payload: String,
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0
)

enum class SyncAction {
    INSERT, UPDATE, DELETE
}