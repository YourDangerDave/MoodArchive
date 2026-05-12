package com.example.moodarchive.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.moodarchive.data.local.db.dao.EntryDao
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.model.SharedPackage
import com.example.moodarchive.util.EncryptionUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ShareRepository(
    private val context: Context,
    private val entryDao: EntryDao
) {
    private val gson = Gson()

    suspend fun exportEntriesForSharing(
        entryIds: List<String>,
        password: String
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "share_export")
        exportDir.mkdirs()

        val entries = mutableListOf<EntryEntity>()
        for (id in entryIds) {
            val entry = entryDao.getEntryById(id)
            if (entry != null) {
                entries.add(entry)
            }
        }

        val sharedPackage = SharedPackage(
            version = 1,
            entries = entries,
            exportedAt = System.currentTimeMillis()
        )

        val jsonFile = File(exportDir, "data.json")
        jsonFile.writeText(gson.toJson(sharedPackage))

        val mediaDir = File(exportDir, "media")
        mediaDir.mkdirs()
        for (entry in entries) {
            for (mediaId in entry.mediaIds) {
                val originalFile = File(context.filesDir, "media/$mediaId")
                if (originalFile.exists()) {
                    originalFile.copyTo(File(mediaDir, originalFile.name), overwrite = true)
                }
            }
        }

        val zipFile = File(context.cacheDir, "moodarchive_share_${System.currentTimeMillis()}.zip")
        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
            exportDir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    val entryName = file.relativeTo(exportDir).path
                    zos.putNextEntry(ZipEntry(entryName))
                    file.inputStream().copyTo(zos)
                    zos.closeEntry()
                }
            }
        }

        exportDir.deleteRecursively()

        val encryptedFile = File(context.cacheDir, "${zipFile.name}.enc")
        EncryptionUtil.encryptFile(zipFile, encryptedFile, password)
        zipFile.delete()

        encryptedFile
    }

    suspend fun importSharedPackage(
        sharedFile: File,
        password: String
    ): ImportResult = withContext(Dispatchers.IO) {
        val decryptedZip = File(context.cacheDir, "import_${System.currentTimeMillis()}.zip")
        val extractDir = File(context.cacheDir, "share_import")

        try {
            EncryptionUtil.decryptFile(sharedFile, decryptedZip, password)
            extractDir.mkdirs()

            ZipFile(decryptedZip).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val outputFile = File(extractDir, entry.name)
                    if (entry.isDirectory) {
                        outputFile.mkdirs()
                    } else {
                        outputFile.parentFile?.mkdirs()
                        zip.getInputStream(entry).use { input ->
                            FileOutputStream(outputFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                }
            }

            val jsonFile = File(extractDir, "data.json")
            if (!jsonFile.exists()) {
                throw ImportException("Файл data.json не найден в архиве")
            }

            val type = object : TypeToken<SharedPackage>() {}.type
            val sharedPackage: SharedPackage = gson.fromJson(jsonFile.readText(), type)

            var newCount = 0
            var updatedCount = 0

            for (incomingEntry in sharedPackage.entries) {
                val existingEntry = entryDao.getEntryById(incomingEntry.id)
                if (existingEntry == null) {
                    entryDao.insertEntry(incomingEntry.copy(isSynced = true))
                    newCount++
                } else if (incomingEntry.syncVersion > existingEntry.syncVersion) {
                    entryDao.updateEntry(
                        incomingEntry.copy(
                            isSynced = true,
                            lastModifiedBy = "shared_user"
                        )
                    )
                    for (mediaId in incomingEntry.mediaIds) {
                        val sourceFile = File(extractDir, "media/$mediaId")
                        if (sourceFile.exists()) {
                            val targetFile = File(context.filesDir, "media/$mediaId")
                            targetFile.parentFile?.mkdirs()
                            sourceFile.copyTo(targetFile, overwrite = true)
                        }
                    }
                    updatedCount++
                }
            }

            val myUpdates = createResponsePackage(sharedPackage.entries.map { it.id })

            ImportResult(newCount, updatedCount, myUpdates)
        } catch (e: Exception) {
            throw ImportException("Failed to import shared package: ${e.message}")
        } finally {
            decryptedZip.delete()
            extractDir.deleteRecursively()
        }
    }

    suspend fun createResponsePackage(
        receivedEntryIds: List<String>
    ): File = withContext(Dispatchers.IO) {
        val responseEntries = mutableListOf<EntryEntity>()
        for (id in receivedEntryIds) {
            val entry = entryDao.getEntryById(id)
            if (entry != null && !entry.isSynced) {
                responseEntries.add(entry)
            }
        }

        val sharedPackage = SharedPackage(
            version = 1,
            entries = responseEntries,
            exportedAt = System.currentTimeMillis()
        )

        val responseFile = File(context.cacheDir, "moodarchive_response_${System.currentTimeMillis()}.json")
        responseFile.writeText(gson.toJson(sharedPackage))
        responseFile
    }

    data class ImportResult(
        val newEntries: Int,
        val updatedEntries: Int,
        val responseFile: File?
    )
}

class ImportException(message: String) : Exception(message)