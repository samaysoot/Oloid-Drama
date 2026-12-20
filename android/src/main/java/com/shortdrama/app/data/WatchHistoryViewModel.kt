package com.shortdrama.app.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WatchHistoryUiState {
    data object Loading : WatchHistoryUiState

    data class Success(val entries: List<HistoryEntry>) : WatchHistoryUiState

    data object Empty : WatchHistoryUiState
}

class WatchHistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WatchHistoryProvider.get(application)

    private val _uiState = MutableStateFlow<WatchHistoryUiState>(WatchHistoryUiState.Loading)
    val uiState: StateFlow<WatchHistoryUiState> = _uiState.asStateFlow()

    val entries: StateFlow<List<HistoryEntry>> = repository.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            repository.observeHistory().collect { list ->
                _uiState.value = if (list.isEmpty()) {
                    WatchHistoryUiState.Empty
                } else {
                    WatchHistoryUiState.Success(list)
                }
            }
        }
    }

    fun remove(episodeId: String) {
        viewModelScope.launch { repository.remove(episodeId) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clear() }
    }
}
