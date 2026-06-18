package com.snapshop.app.feature.subscription.success

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class SubscriptionSuccessViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionSuccessUiState())
    val uiState: StateFlow<SubscriptionSuccessUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SubscriptionSuccessUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        startCountdown()
    }

    fun onAction(action: SubscriptionSuccessUiAction) {
        when (action) {
            SubscriptionSuccessUiAction.StartShoppingClicked -> Unit
        }
    }

    private fun startCountdown() {
        viewModelScope.launch {
            for (i in 3 downTo 1) {
                _uiState.update { it.copy(countdown = i) }
                delay(1000)
            }
            sendEvent(SubscriptionSuccessUiEvent.NavigateToHome)
        }
    }

    private fun sendEvent(event: SubscriptionSuccessUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
