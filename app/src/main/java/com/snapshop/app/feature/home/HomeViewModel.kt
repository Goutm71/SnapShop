package com.snapshop.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.navigation.NavTimingTracker
import com.snapshop.app.core.util.DispatcherProvider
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
class HomeViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<HomeUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        NavTimingTracker.viewModelInit("Home")
        loadProfile()
    }

    fun onAction(action: HomeUiAction) {
        when (action) {
            HomeUiAction.Refresh -> loadProfile(force = true)
            HomeUiAction.TakePhotoClicked -> handleTakePhoto()
        }
    }

    private fun loadProfile(force: Boolean = false) {
        if (!force && _uiState.value is HomeUiState.Success) return

        viewModelScope.launch(dispatchers.io) {
            NavTimingTracker.repositoryCallStart("Home", "getProfile")
            profileRepository.getProfile().collect { result ->
                when (result) {
                    is ApiResult.Loading -> {
                        if (_uiState.value !is HomeUiState.Success) {
                            _uiState.update { HomeUiState.Loading }
                        }
                    }
                    is ApiResult.Success -> {
                        NavTimingTracker.repositoryCallEnd("Home", "getProfile", "success")
                        _uiState.update { HomeUiState.Success(user = result.data) }
                    }
                    is ApiResult.Error -> {
                        NavTimingTracker.repositoryCallEnd("Home", "getProfile", "error")
                        _uiState.update { HomeUiState.Error(message = result.message) }
                    }
                }
            }
        }
    }

    private fun handleTakePhoto() {
        val state = _uiState.value
        if (state !is HomeUiState.Success) return

        if (state.user.quota.hasQuotaRemaining) {
            sendEvent(HomeUiEvent.NavigateToCamera)
        } else {
            sendEvent(HomeUiEvent.NavigateToSubscription)
        }
    }

    private fun sendEvent(event: HomeUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
