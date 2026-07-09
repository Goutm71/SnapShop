package com.snapshop.app.feature.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.R
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.navigation.NavTimingTracker
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.ProfileRepository
import com.snapshop.app.feature.camera.CameraCaptureManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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
    @ApplicationContext private val context: Context,
    private val profileRepository: ProfileRepository,
    private val captureManager: CameraCaptureManager,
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
            HomeUiAction.UploadFromGalleryClicked -> handleUploadFromGallery()
            is HomeUiAction.GalleryImageSelected -> handleGalleryImage(action.uri)
            HomeUiAction.MembershipClicked -> sendEvent(HomeUiEvent.NavigateToSubscription)
        }
    }

    fun refreshOnTabVisible() {
        loadProfile(force = true)
    }

    fun syncFromCache() {
        profileRepository.cachedProfile()?.let { cached ->
            _uiState.update { HomeUiState.Success(user = cached) }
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
        if (!hasQuotaRemaining()) {
            sendEvent(HomeUiEvent.NavigateToSubscription)
            return
        }
        sendEvent(HomeUiEvent.NavigateToCamera)
    }

    private fun handleUploadFromGallery() {
        if (!hasQuotaRemaining()) {
            sendEvent(HomeUiEvent.NavigateToSubscription)
            return
        }
        sendEvent(HomeUiEvent.LaunchGalleryPicker)
    }

    private fun handleGalleryImage(uri: Uri?) {
        if (uri == null) return

        viewModelScope.launch(dispatchers.io) {
            setGalleryProcessing(true)
            captureManager.processGalleryImage(uri)
                .onSuccess { image ->
                    setGalleryProcessing(false)
                    sendEvent(HomeUiEvent.NavigateToConfirmPhoto(image.uri.toString()))
                }
                .onFailure { error ->
                    setGalleryProcessing(false)
                    sendEvent(
                        HomeUiEvent.ShowToast(
                            error.message ?: context.getString(R.string.camera_error_gallery_unavailable),
                        ),
                    )
                }
        }
    }

    private fun hasQuotaRemaining(): Boolean {
        val state = _uiState.value
        return state is HomeUiState.Success && state.user.quota.hasQuotaRemaining
    }

    private fun setGalleryProcessing(isProcessing: Boolean) {
        _uiState.update { current ->
            if (current is HomeUiState.Success) {
                current.copy(isProcessingGalleryImage = isProcessing)
            } else {
                current
            }
        }
    }

    private fun sendEvent(event: HomeUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
