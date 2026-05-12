package com.example.moodarchive.data.model

data class MoodEntry(
    val id: String,
    val title: String,
    val text: String,
    val emotion: Emotion,
    val createdAt: Long,
    val updatedAt: Long,
    val latitude: Double?,
    val longitude: Double?,
    val mediaIds: List<String>
)