package com.example.moodarchive.ui.screens.share

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.repository.EntryRepository
import com.example.moodarchive.data.repository.ShareRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ShareViewModel(
    private val context: Context,
    private val entryRepository: EntryRepository,
    private val shareRepository: ShareRepository
) : ViewModel() {

    val allEntries: StateFlow<List<EntryEntity>> = entryRepository.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()

    fun toggleSelection(entryId: String) {
        _selectedIds.update { ids ->
            if (ids.contains(entryId)) ids - entryId else ids + entryId
        }
    }

    fun exportAndShare(password: String, onFileReady: (File) -> Unit) {
        viewModelScope.launch {
            try {
                val file = shareRepository.exportEntriesForSharing(
                    _selectedIds.value.toList(),
                    password
                )
                onFileReady(file)
            } catch (e: Exception) {
                // ошибка
            }
        }
    }

    fun importSharedFile(uri: Uri, password: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val tempFile = File(context.cacheDir, "import_${System.currentTimeMillis()}.enc")
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                if (!tempFile.exists() || tempFile.length() == 0L) {
                    onResult("Файл пуст или не найден")
                    return@launch
                }
                val result = shareRepository.importSharedPackage(tempFile, password)
                tempFile.delete()
                onResult("Импортировано: ${result.newEntries} новых, ${result.updatedEntries} обновлено")
            } catch (e: Exception) {
                onResult("Ошибка импорта: ${e.message}")
            }
        }
    }
}