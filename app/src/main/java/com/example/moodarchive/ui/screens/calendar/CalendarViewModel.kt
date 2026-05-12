package com.example.moodarchive.ui.screens.calendar

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.repository.EntryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.coroutines.cancellation.CancellationException

class CalendarViewModel(
    private val entryRepository: EntryRepository
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(Date())
    val currentMonth: StateFlow<Date> = _currentMonth.asStateFlow()


    private val _selectedDate = MutableStateFlow("")
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _entriesByDate = MutableStateFlow<Map<String, List<EntryEntity>>>(emptyMap())
    val entriesByDate: StateFlow<Map<String, List<EntryEntity>>> = _entriesByDate.asStateFlow()

    private val _dayEntries = MutableStateFlow<List<EntryEntity>>(emptyList())
    val dayEntries: StateFlow<List<EntryEntity>> = _dayEntries.asStateFlow()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        loadMonthData()
        viewModelScope.launch {
            _selectedDate.collect { dateKey ->
                Log.d("CalendarVM", "Выбрана дата: $dateKey")
                if (dateKey.isNotEmpty()) {
                    loadDayEntries(dateKey)
                }
            }
        }
    }

    private fun loadMonthData() {
        viewModelScope.launch(Dispatchers.IO) {
            val all = mutableListOf<EntryEntity>()
            try {
                val start = getMonthStart(_currentMonth.value)
                val end = getMonthEnd(_currentMonth.value)
                entryRepository.getEntriesByMonth(start, end)
                    .catch { it.printStackTrace() }
                    .collect { all.addAll(it); throw CancellationException("ok") }
            } catch (_: CancellationException) {}

            val map = mutableMapOf<String, List<EntryEntity>>()
            all.forEach { entry ->
                val key = dateFormat.format(Date(entry.createdAt))
                map[key] = (map[key] ?: emptyList()) + entry
            }
            _entriesByDate.value = map
        }
    }


    private fun loadDayEntries(dateKey: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = mutableListOf<EntryEntity>()
            try {
                val start = getStartOfDay(dateKey)
                val end = getEndOfDay(dateKey)
                entryRepository.getEntriesByDate(start, end)
                    .catch { it.printStackTrace() }
                    .collect { all.addAll(it); throw CancellationException("ok") }
            } catch (_: CancellationException) {}
            _dayEntries.value = all
        }
    }

    fun previousMonth() {
        _currentMonth.value = Calendar.getInstance().apply { time = _currentMonth.value; add(Calendar.MONTH, -1) }.time
        _dayEntries.value = emptyList()
        loadMonthData()
    }

    fun nextMonth() {
        _currentMonth.value = Calendar.getInstance().apply { time = _currentMonth.value; add(Calendar.MONTH, 1) }.time
        _dayEntries.value = emptyList()
        loadMonthData()
    }

    fun selectDate(dateKey: String) { _selectedDate.value = dateKey }

    fun getDaysInMonth(date: Date): List<Int> {
        val cal = Calendar.getInstance().apply { time = date }
        return (1..cal.getActualMaximum(Calendar.DAY_OF_MONTH)).toList()
    }

    fun getFirstDayOfWeek(date: Date): Int {
        val cal = Calendar.getInstance().apply { time = date; set(Calendar.DAY_OF_MONTH, 1) }
        return if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) 7 else cal.get(Calendar.DAY_OF_WEEK) - 1
    }

    fun getDateKey(date: Date, day: Int): String {
        val cal = Calendar.getInstance().apply { time = date; set(Calendar.DAY_OF_MONTH, day); set(Calendar.HOUR_OF_DAY, 12) }
        return dateFormat.format(cal.time)
    }

    private fun getStartOfDay(dateKey: String): Long {
        val d = dateFormat.parse(dateKey) ?: return 0
        return Calendar.getInstance().apply {
            time = d
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun getEndOfDay(dateKey: String): Long {
        val d = dateFormat.parse(dateKey) ?: return 0
        return Calendar.getInstance().apply {
            time = d
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    private fun getMonthStart(date: Date): Long {
        return Calendar.getInstance().apply { time = date; set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
    }

    private fun getMonthEnd(date: Date): Long {
        return Calendar.getInstance().apply { time = date; set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH)); set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999) }.timeInMillis
    }
}