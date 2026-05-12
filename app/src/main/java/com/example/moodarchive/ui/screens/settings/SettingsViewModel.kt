package com.example.moodarchive.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodarchive.data.local.datastore.SettingsDataStore
import com.example.moodarchive.domain.usecase.ExportEntriesUseCase
import com.example.moodarchive.data.repository.EntryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore,
    private val exportEntriesUseCase: ExportEntriesUseCase
) : ViewModel() {

    val themeMode: StateFlow<String> = settingsDataStore.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "light")

    val pinEnabled: StateFlow<Boolean> = settingsDataStore.pinEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun toggleTheme() {
        viewModelScope.launch {
            val current = settingsDataStore.themeMode.first()
            settingsDataStore.setThemeMode(if (current == "dark") "light" else "dark")
        }
    }

    fun togglePin() {
        viewModelScope.launch {
            settingsDataStore.setPinEnabled(!pinEnabled.value)
        }
    }

    fun exportEntries(onFileReady: (File) -> Unit) {
        viewModelScope.launch {
            try {
                // Экспортируем все записи
                val allEntries = emptyList<String>() // Получи все ID через репозиторий
                // val file = exportEntriesUseCase.exportToPdf(allEntries)
                // onFileReady(file)
            } catch (e: Exception) {
                // Обработка ошибки
            }
        }
    }
}