package com.shortdrama.app.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DramaDetailUiState {
    data object Loading : DramaDetailUiState

    data class Success(val drama: Drama) : DramaDetailUiState

    data object NotFound : DramaDetailUiState
}

class DramaDetailViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<DramaDetailUiState>(DramaDetailUiState.Loading)
    val uiState: StateFlow<DramaDetailUiState> = _uiState.asStateFlow()

    private var loadedId: String? = null

    fun load(id: String) {
        if (loadedId == id) return
        loadedId = id
        _uiState.value = DramaDetailUiState.Loading
        viewModelScope.launch {
            val drama = DramaRepositoryProvider.instance.getDrama(id)
            _uiState.value = if (drama == null) {
                DramaDetailUiState.NotFound
            } else {
                DramaDetailUiState.Success(drama)
            }
        }
    }
}
