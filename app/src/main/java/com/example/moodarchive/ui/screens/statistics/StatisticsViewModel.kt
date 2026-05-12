package com.example.moodarchive.ui.screens.statistics

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.model.Emotion
import com.example.moodarchive.data.repository.EntryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class StatisticsViewModel(
    private val entryRepository: EntryRepository
) : ViewModel() {

    private val _emotionStats = MutableStateFlow<Map<Emotion, Int>>(emptyMap())
    val emotionStats: StateFlow<Map<Emotion, Int>> = _emotionStats.asStateFlow()

    private val _totalEntries = MutableStateFlow(0)
    val totalEntries: StateFlow<Int> = _totalEntries.asStateFlow()

    init {
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val allEntries = mutableListOf<EntryEntity>()

            try {
                val cal = Calendar.getInstance()
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val monthStart = cal.timeInMillis

                cal.add(Calendar.MONTH, 1)
                val monthEnd = cal.timeInMillis

                Log.d("StatsVM", "Загрузка: $monthStart - $monthEnd")

                entryRepository.getEntriesByMonth(monthStart, monthEnd)
                    .catch { Log.e("StatsVM", "Ошибка", it) }
                    .collect { batch ->
                        Log.d("StatsVM", "Получено: ${batch.size}")
                        allEntries.addAll(batch)
                        throw CancellationException("Данные получены")
                    }
            } catch (_: CancellationException) {
                // ok
            } catch (e: Exception) {
                Log.e("StatsVM", "Ошибка", e)
                _emotionStats.value = emptyMap()
                _totalEntries.value = 0
                return@launch
            }

            val stats = mutableMapOf<Emotion, Int>()
            for (entry in allEntries) {
                stats[entry.emotion] = (stats[entry.emotion] ?: 0) + 1
            }

            Log.d("StatsVM", "Всего: ${allEntries.size}, стата: $stats")
            _emotionStats.value = stats
            _totalEntries.value = allEntries.size
        }
    }
}