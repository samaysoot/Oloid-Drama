package com.shortdrama.app.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val dramas: List<Drama> = emptyList(),
    val errorMessage: String? = null,
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching {
                DramaRepository.dramas
            }.onSuccess { dramas ->
                _uiState.value = HomeUiState(isLoading = false, dramas = dramas)
            }.onFailure { error ->
                _uiState.value = HomeUiState(
                    isLoading = false,
                    errorMessage = error.message ?: "Something went wrong",
                )
            }
        }
    }
}
