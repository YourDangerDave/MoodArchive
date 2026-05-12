package com.example.moodarchive.data.repository

import android.content.Context
import android.net.Uri
import com.example.moodarchive.data.local.db.dao.MediaDao
import com.example.moodarchive.data.local.db.entity.MediaEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MediaRepository(private val context: Context) {

    private val mediaDir = File(context.filesDir, "media").apply {
        if (!exists()) mkdirs()
    }

    suspend fun saveImageFromUri(uri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            val fileName = "IMG_${System.currentTimeMillis()}.jpg"
            val file = File(mediaDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            if (file.exists() && file.length() > 0) file else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun saveFileFromUri(uri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            val fileName = uri.lastPathSegment ?: "file_${System.currentTimeMillis()}"
            val file = File(mediaDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            if (file.exists() && file.length() > 0) file else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun saveAudioFile(tempFile: File): File {
        val fileName = "AUD_${System.currentTimeMillis()}.m4a"
        val targetFile = File(mediaDir, fileName)
        tempFile.copyTo(targetFile, overwrite = true)
        tempFile.delete()
        return targetFile
    }

    suspend fun saveMediaFile(media: MediaEntity) = withContext(Dispatchers.IO) {
        // Файл уже сохранён на этом этапе
    }

    fun deleteMediaFile(mediaId: String) {
        try {
            // Удаляем все файлы, начинающиеся с этого mediaId
            mediaDir.listFiles()?.filter { it.name.startsWith(mediaId) || it.nameWithoutExtension == mediaId }?.forEach {
                it.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}