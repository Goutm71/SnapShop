package com.snapshop.app.feature.search.nomatch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class NoMatchViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(NoMatchUiState())
    val uiState: StateFlow<NoMatchUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<NoMatchUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: NoMatchUiAction) {
        when (action) {
            NoMatchUiAction.TryNewPhotoClicked -> {
                sendEvent(NoMatchUiEvent.NavigateToCamera)
            }
            NoMatchUiAction.GoBackHomeClicked, NoMatchUiAction.CloseClicked -> Unit
        }
    }

    private fun sendEvent(event: NoMatchUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
