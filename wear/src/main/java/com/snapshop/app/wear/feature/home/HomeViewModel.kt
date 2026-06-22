package com.snapshop.app.wear.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.wear.phone.PhoneActionLauncher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val phoneActionLauncher: PhoneActionLauncher,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<HomeUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: HomeUiAction) {
        when (action) {
            HomeUiAction.ScanOnPhoneClicked -> openCameraOnPhone()
            HomeUiAction.RecentSearchesClicked -> sendEvent(HomeUiEvent.NavigateToRecentSearches)
            HomeUiAction.DismissMessage -> _uiState.update { it.copy(phoneActionMessage = null) }
        }
    }

    private fun openCameraOnPhone() {
        viewModelScope.launch {
            _uiState.update { it.copy(isOpeningPhone = true, phoneActionMessage = null) }
            val opened = phoneActionLauncher.openCameraOnPhone()
            _uiState.update {
                it.copy(
                    isOpeningPhone = false,
                    phoneActionMessage = if (opened) null else "Phone unavailable",
                )
            }
        }
    }

    private fun sendEvent(event: HomeUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }
}
