package com.shortdrama.app.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class SettingsUiState(
    val darkMode: Boolean = false,
    val miniPlayer: Boolean = false,
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        repository.darkModeFlow
            .onEach { value -> _uiState.value = _uiState.value.copy(darkMode = value) }
            .launchIn(viewModelScope)
        repository.miniPlayerFlow
            .onEach { value -> _uiState.value = _uiState.value.copy(miniPlayer = value) }
            .launchIn(viewModelScope)
    }

    fun setDarkMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(darkMode = enabled)
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setMiniPlayer(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(miniPlayer = enabled)
        viewModelScope.launch { repository.setMiniPlayer(enabled) }
    }
}
