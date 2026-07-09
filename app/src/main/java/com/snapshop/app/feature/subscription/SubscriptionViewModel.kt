package com.snapshop.app.feature.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.User
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.ProfileRepository
import com.snapshop.app.data.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val profileRepository: ProfileRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SubscriptionUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadData()
    }

    fun onAction(action: SubscriptionUiAction) {
        when (action) {
            is SubscriptionUiAction.SelectPlan -> {
                _uiState.update { it.copy(selectedPlanId = action.planId) }
            }
            SubscriptionUiAction.SubscribeClicked,
            SubscriptionUiAction.SwitchPlanClicked,
            -> subscribe()
            SubscriptionUiAction.CancelPlanClicked -> sendEvent(SubscriptionUiEvent.NavigateBack)
            SubscriptionUiAction.BackClicked -> Unit
            SubscriptionUiAction.MaybeLaterClicked -> Unit
            SubscriptionUiAction.Refresh -> loadData()
        }
    }

    private fun loadData() {
        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val user = loadUser()
            when (
                val plansResult = subscriptionRepository.getPlans().first { it !is ApiResult.Loading }
            ) {
                is ApiResult.Success -> applyLoadedData(user, plansResult.data)
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = plansResult.message)
                    }
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private suspend fun loadUser(): User? {
        profileRepository.cachedProfile()?.let { cached ->
            applyUserSubscription(cached)
            return cached
        }

        return when (
            val profileResult = profileRepository.getProfile().first { it !is ApiResult.Loading }
        ) {
            is ApiResult.Success -> {
                applyUserSubscription(profileResult.data)
                profileResult.data
            }
            else -> null
        }
    }

    private fun applyLoadedData(user: User?, plans: List<com.snapshop.app.core.model.SubscriptionPlan>) {
        val isSubscribed = user?.isSubscribed == true
        val currentPlanId = user?.let { resolveCurrentPlanId(it, plans) }
        val defaultSelectedId = when {
            isSubscribed && currentPlanId != null -> currentPlanId
            else -> plans.firstOrNull { it.isPopular }?.id ?: plans.firstOrNull()?.id
        }

        _uiState.update {
            it.copy(
                plans = plans,
                isSubscribed = isSubscribed,
                currentPlanId = currentPlanId,
                currentPlanName = if (isSubscribed) user?.planName?.ifBlank { "Yearly Plan" }.orEmpty() else "",
                currentPlanRenewsOn = if (isSubscribed) "Renews Apr 19, 2027" else "",
                currentPlanPrice = user?.billingCycle?.takeIf { price -> price.contains("$") }.orEmpty(),
                selectedPlanId = defaultSelectedId,
                isLoading = false,
                errorMessage = null,
            )
        }
    }

    private fun applyUserSubscription(user: User) {
        _uiState.update { state ->
            val currentPlanId = resolveCurrentPlanId(user, state.plans)
            state.copy(
                isSubscribed = user.isSubscribed,
                currentPlanId = currentPlanId ?: state.currentPlanId,
                currentPlanName = if (user.isSubscribed) {
                    user.planName.ifBlank { "Yearly Plan" }
                } else {
                    ""
                },
                currentPlanRenewsOn = if (user.isSubscribed) "Renews Apr 19, 2027" else "",
                currentPlanPrice = user.billingCycle?.takeIf { it.contains("$") }.orEmpty(),
                selectedPlanId = currentPlanId ?: state.selectedPlanId,
            )
        }
    }

    private fun subscribe() {
        val planId = _uiState.value.selectedPlanId ?: return
        val selectedPlan = _uiState.value.plans.firstOrNull { it.id == planId } ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubscribing = true) }
            delay(1000)
            applySubscriptionLocally(selectedPlan)
            _uiState.update { it.copy(isSubscribing = false) }
            sendEvent(SubscriptionUiEvent.NavigateToSuccess)
        }
    }

    private fun applySubscriptionLocally(plan: com.snapshop.app.core.model.SubscriptionPlan) {
        val currentUser = profileRepository.cachedProfile() ?: return
        profileRepository.cacheProfile(currentUser.withSelectedPlan(plan))
    }

    private fun sendEvent(event: SubscriptionUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
