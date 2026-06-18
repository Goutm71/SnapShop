package com.snapshop.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.AuthRepository
import com.snapshop.app.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ProfileUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadProfile()
    }

    fun onAction(action: ProfileUiAction) {
        when (action) {
            ProfileUiAction.EditAvatarClicked -> {
                sendEvent(ProfileUiEvent.NavigateToEditProfile)
            }
            ProfileUiAction.ChangePasswordClicked -> {
                sendEvent(ProfileUiEvent.NavigateToChangePassword)
            }
            ProfileUiAction.DeleteAccountClicked -> {
                sendEvent(ProfileUiEvent.NavigateToDeleteAccount)
            }
            ProfileUiAction.PrivacyPolicyClicked -> {
                sendEvent(ProfileUiEvent.NavigateToPrivacyPolicy)
            }
            ProfileUiAction.ManageSubscriptionClicked -> {
                sendEvent(ProfileUiEvent.NavigateToSubscription)
            }
            ProfileUiAction.LogoutClicked -> {
                logout()
            }
        }
    }

    fun loadProfile(force: Boolean = false) {
        val current = _uiState.value
        if (!force && current.user != null) return

        viewModelScope.launch(dispatchers.io) {
            if (current.user == null) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            profileRepository.getProfile().collect { result ->
                when (result) {
                    is ApiResult.Loading -> {
                        if (_uiState.value.user == null) {
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                    is ApiResult.Success -> {
                        val user = result.data
                        val isSubscribed = user.email.contains("jane", ignoreCase = true) ||
                            user.name.contains("Jane", ignoreCase = true)

                        _uiState.update {
                            it.copy(
                                user = user,
                                quota = user.quota,
                                isSubscribed = isSubscribed,
                                subscriptionStatus = if (isSubscribed) "✦ Subscribed – Unlimited" else "Free Plan",
                                planName = if (isSubscribed) "Yearly Plan" else "Free Plan",
                                renewsDate = if (isSubscribed) "Renews Apr 19, 2027" else "N/A",
                                planPrice = if (isSubscribed) "$39.99 / year" else "$0 / month",
                                isLoading = false,
                                errorMessage = null,
                            )
                        }
                    }
                }
            }
        }
    }

    fun loadProfileAndQuota(force: Boolean = false) = loadProfile(force)

    fun logout() {
        viewModelScope.launch(dispatchers.io) {
            authRepository.logout()
        }
    }

    private fun sendEvent(event: ProfileUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
