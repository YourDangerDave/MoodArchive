package com.example.moodarchive.domain.usecase

import android.content.Context
import com.example.moodarchive.data.repository.EntryRepository
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ExportEntriesUseCase(
    private val context: Context,
    private val entryRepository: EntryRepository
) {
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru"))

    suspend fun exportToPdf(entryIds: List<String>): File {
        val exportFile = File(context.cacheDir, "moodarchive_export_${System.currentTimeMillis()}.html")

        val html = buildString {
            appendLine("<!DOCTYPE html><html><head><meta charset='UTF-8'>")
            appendLine("<style>body{font-family:sans-serif;max-width:800px;margin:0 auto;padding:20px}")
            appendLine(".entry{border:1px solid #ccc;margin:10px 0;padding:15px;border-radius:8px}")
            appendLine(".emotion{font-size:1.2em;font-weight:bold}.date{color:#666;font-size:0.9em}")
            appendLine(".title{font-size:1.3em;margin:10px 0}.text{margin:10px 0}")
            appendLine("</style></head><body><h1>MoodArchive — Экспорт записей</h1>")

            val entries = entryIds.mapNotNull { entryRepository.getEntryById(it) }

            entries.forEach { entry ->
                appendLine("<div class='entry'>")
                appendLine("<div class='emotion'>${entry.emotion.emoji} ${entry.emotion.label}</div>")
                appendLine("<div class='date'>${dateFormat.format(Date(entry.createdAt))}</div>")
                if (entry.title.isNotEmpty()) {
                    appendLine("<div class='title'>${entry.title}</div>")
                }
                if (entry.text.isNotEmpty()) {
                    appendLine("<div class='text'>${entry.text.replace("\n", "<br>")}</div>")
                }
                if (entry.mediaIds.isNotEmpty()) {
                    appendLine("<div style='color:#888'>📎 Вложений: ${entry.mediaIds.size}</div>")
                }
                appendLine("</div>")
            }
            appendLine("</body></html>")
        }

        exportFile.writeText(html, Charsets.UTF_8)
        return exportFile
    }
}