package com.shortdrama.app.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    data object Idle : SearchUiState

    data object Loading : SearchUiState

    data class Success(val dramas: List<Drama>) : SearchUiState

    data object Empty : SearchUiState
}

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DramaRepositoryProvider.instance
    private val recentSearchRepository = RecentSearchRepository(application.applicationContext)

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val recentSearches: StateFlow<List<String>> = recentSearchRepository.recentSearches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var searchJob: Job? = null

    fun search(query: String, immediate: Boolean = false) {
        val trimmed = query.trim()
        searchJob?.cancel()
        if (trimmed.isEmpty()) {
            _uiState.value = SearchUiState.Idle
            return
        }
        _uiState.value = SearchUiState.Loading
        searchJob = viewModelScope.launch {
            if (!immediate) delay(DEBOUNCE_MS)
            val results = repository.search(trimmed)
            _uiState.value = if (results.isEmpty()) {
                SearchUiState.Empty
            } else {
                SearchUiState.Success(results)
            }
        }
    }

    fun saveRecentSearch(query: String) {
        viewModelScope.launch { recentSearchRepository.add(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { recentSearchRepository.clear() }
    }

    companion object {
        const val DEBOUNCE_MS = 300L
    }
}
