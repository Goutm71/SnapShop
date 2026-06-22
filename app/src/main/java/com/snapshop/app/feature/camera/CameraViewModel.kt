package com.snapshop.app.feature.camera

import android.content.Context
import androidx.camera.view.PreviewView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.R
import com.snapshop.app.core.navigation.NavTimingTracker
import com.snapshop.app.core.util.DispatcherProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionManager: CameraPermissionManager,
    private val captureManager: CameraCaptureManager,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CameraUiState>(CameraUiState.Idle)
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<CameraUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private var hasRequestedPermission = false

    init {
        NavTimingTracker.viewModelInit("Camera")
        onAction(CameraUiAction.Initialize)
    }

    fun onAction(action: CameraUiAction) {
        when (action) {
            CameraUiAction.Initialize -> initialize()
            CameraUiAction.RequestPermission -> Unit
            is CameraUiAction.PermissionResult -> handlePermissionResult(action)
            CameraUiAction.OpenSettings -> sendEvent(CameraUiEvent.OpenAppSettings)
            CameraUiAction.PreviewBound -> onPreviewBound()
            is CameraUiAction.PreviewBindFailed -> setError(
                message = action.message,
                type = CameraErrorType.CameraUnavailable,
            )
            CameraUiAction.CapturePhoto -> capturePhoto()
            CameraUiAction.ToggleFlash -> toggleFlash()
            CameraUiAction.OpenGallery -> Unit
            is CameraUiAction.GalleryImageSelected -> handleGallerySelection(action.uri)
            CameraUiAction.Close -> Unit
            CameraUiAction.Retry -> initialize()
        }
    }

    fun releaseCamera() {
        captureManager.releaseAsync()
    }

    fun bindPreview(lifecycleOwner: androidx.lifecycle.LifecycleOwner, previewView: PreviewView) {
        viewModelScope.launch(dispatchers.main) {
            captureManager.bindPreview(lifecycleOwner, previewView)
                .onSuccess { onAction(CameraUiAction.PreviewBound) }
                .onFailure { error ->
                    onAction(
                        CameraUiAction.PreviewBindFailed(
                            error.message ?: context.getString(R.string.camera_error_unavailable),
                        ),
                    )
                }
        }
    }

    override fun onCleared() {
        captureManager.releaseAsync()
        super.onCleared()
    }

    private fun initialize() {
        if (permissionManager.hasCameraPermission()) {
            _uiState.update {
                CameraUiState.PreviewReady(
                    flashMode = captureManager.currentFlashMode(),
                )
            }
            return
        }

        _uiState.update {
            CameraUiState.PermissionRequired(
                status = CameraPermissionStatus.Denied,
                message = context.getString(R.string.camera_permission_rationale),
            )
        }
    }

    private fun handlePermissionResult(action: CameraUiAction.PermissionResult) {
        val status = permissionManager.resolvePermissionStatus(
            isGranted = action.isGranted,
            shouldShowRationale = action.shouldShowRationale,
            hasRequestedBefore = hasRequestedPermission,
        )
        hasRequestedPermission = true

        if (status == CameraPermissionStatus.Granted) {
            _uiState.update {
                CameraUiState.PreviewReady(
                    flashMode = captureManager.currentFlashMode(),
                )
            }
            return
        }

        _uiState.update {
            CameraUiState.PermissionRequired(
                status = status,
                message = when (status) {
                    CameraPermissionStatus.PermanentlyDenied ->
                        context.getString(R.string.camera_permission_permanently_denied)
                    else -> context.getString(R.string.camera_permission_denied)
                },
            )
        }
    }

    private fun onPreviewBound() {
        if (_uiState.value is CameraUiState.PreviewReady) return
        if (permissionManager.hasCameraPermission()) {
            _uiState.update {
                CameraUiState.PreviewReady(
                    flashMode = captureManager.currentFlashMode(),
                )
            }
        }
    }

    private fun capturePhoto() {
        val currentState = _uiState.value
        if (currentState !is CameraUiState.PreviewReady) {
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { CameraUiState.Capturing }

            captureManager.capturePhoto()
                .onSuccess { image ->
                    _uiState.update { CameraUiState.Captured(image) }
                    sendEvent(CameraUiEvent.NavigateToSearchScope(image.uri.toString()))
                }
                .onFailure { error ->
                    setError(
                        message = error.message ?: context.getString(R.string.camera_error_capture_failed),
                        type = mapErrorType(error),
                    )
                }
        }
    }

    private fun handleGallerySelection(uri: android.net.Uri?) {
        if (uri == null) {
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { CameraUiState.Capturing }

            captureManager.processGalleryImage(uri)
                .onSuccess { image ->
                    _uiState.update { CameraUiState.Captured(image) }
                    sendEvent(CameraUiEvent.NavigateToSearchScope(image.uri.toString()))
                }
                .onFailure { error ->
                    setError(
                        message = error.message ?: context.getString(R.string.camera_error_gallery_unavailable),
                        type = mapErrorType(error),
                    )
                }
        }
    }

    private fun toggleFlash() {
        val flashMode = captureManager.toggleFlash()
        _uiState.update { state ->
            if (state is CameraUiState.PreviewReady) {
                state.copy(
                    flashMode = flashMode,
                    isFlashEnabled = flashMode == CameraFlashMode.On,
                )
            } else {
                state
            }
        }
    }

    private fun setError(message: String, type: CameraErrorType) {
        _uiState.update {
            CameraUiState.Error(
                message = message,
                type = type,
            )
        }
    }

    private fun mapErrorType(error: Throwable): CameraErrorType {
        val message = error.message.orEmpty()
        return when {
            message.contains("5MB", ignoreCase = true) ->
                CameraErrorType.FileTooLarge
            message.contains("Unsupported", ignoreCase = true) ->
                CameraErrorType.UnsupportedFormat
            message.contains("Camera is not ready", ignoreCase = true) ->
                CameraErrorType.CameraUnavailable
            else -> CameraErrorType.CaptureFailed
        }
    }

    private fun sendEvent(event: CameraUiEvent) {
        _uiEvent.trySend(event)
    }
}
