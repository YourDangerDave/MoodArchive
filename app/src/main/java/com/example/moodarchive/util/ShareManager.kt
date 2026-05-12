package com.example.moodarchive.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object ShareManager {
    /**
     * Открывает системный диалог для отправки файла через:
     * - Bluetooth
     * - Nearby Share
     * - WhatsApp, Telegram и другие мессенджеры
     * - Email
     */
    fun shareFile(context: Context, file: File, mimeType: String = "application/octet-stream") {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "MoodArchive: Поделиться записями дневника")
            putExtra(Intent.EXTRA_TEXT, "Отправляю тебе свои записи из MoodArchive. Пароль для расшифровки я сообщу отдельно.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(shareIntent, "Поделиться записями")
        context.startActivity(chooser)
    }

    /**
     * Открывает полученный файл .moodarchive для импорта
     */
    fun openImportIntent(uri: Uri): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/octet-stream")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}