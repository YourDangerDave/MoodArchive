package com.example.moodarchive.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.model.Emotion
import com.example.moodarchive.domain.usecase.GetEntriesUseCase
import com.example.moodarchive.domain.usecase.SearchEntriesUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getEntriesUseCase: GetEntriesUseCase,
    private val searchEntriesUseCase: SearchEntriesUseCase
) : ViewModel() {

    private val _currentFilter = MutableStateFlow("Все")
    val currentFilter: StateFlow<String> = _currentFilter.asStateFlow()

    private val _sortOrder = MutableStateFlow("newest")
    val sortOrder: StateFlow<String> = _sortOrder.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val entries: StateFlow<List<EntryEntity>> = combine(
        _currentFilter,
        _sortOrder
    ) { filter, sort ->
        Pair(filter, sort)
    }.flatMapLatest { (filter, sort) ->
        val flow = when {
            filter == "Все" -> getEntriesUseCase()
            Emotion.values().any { it.label == filter } -> {
                val emotion = Emotion.values().first { it.label == filter }
                searchEntriesUseCase.searchByEmotion(emotion)
            }
            else -> getEntriesUseCase()
        }
        flow.map { list ->
            if (sort == "newest") list.sortedByDescending { it.createdAt }
            else list.sortedBy { it.createdAt }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(filter: String) { _currentFilter.value = filter }
    fun sortBy(order: String) { _sortOrder.value = order }
}