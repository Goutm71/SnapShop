package com.snapshop.app.feature.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.SubscriptionRepository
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
class SubscriptionViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SubscriptionUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadPlans()
    }

    fun onAction(action: SubscriptionUiAction) {
        when (action) {
            is SubscriptionUiAction.SelectPlan -> {
                _uiState.update { it.copy(selectedPlanId = action.planId) }
            }
            SubscriptionUiAction.SubscribeClicked -> subscribe()
            SubscriptionUiAction.BackClicked -> Unit
            SubscriptionUiAction.MaybeLaterClicked -> Unit
            SubscriptionUiAction.Refresh -> loadPlans()
        }
    }

    private fun loadPlans() {
        viewModelScope.launch(dispatchers.io) {
            subscriptionRepository.getPlans().collect { result ->
                when (result) {
                    is ApiResult.Loading -> {
                        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is ApiResult.Success -> {
                        val plans = result.data
                        val defaultSelectedId = plans.firstOrNull { it.isPopular }?.id 
                            ?: plans.firstOrNull()?.id
                        _uiState.update {
                            it.copy(
                                plans = plans,
                                selectedPlanId = defaultSelectedId,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    private fun subscribe() {
        val selectedId = _uiState.value.selectedPlanId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubscribing = true) }
            // Simulate network processing delay for subscribing
            delay(1000)
            _uiState.update { it.copy(isSubscribing = false) }
            sendEvent(SubscriptionUiEvent.NavigateToSuccess)
        }
    }

        private fun sendEvent(event: SubscriptionUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
