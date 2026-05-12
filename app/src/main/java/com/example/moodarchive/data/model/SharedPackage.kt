package com.example.moodarchive.data.model

import com.example.moodarchive.data.local.db.entity.EntryEntity

data class SharedPackage(
    val version: Int,
    val entries: List<EntryEntity>,
    val exportedAt: Long
)