package com.snapshop.app.feature.camera

import com.snapshop.app.core.model.CapturedImageModel

enum class CameraErrorType {
    CameraUnavailable,
    CaptureFailed,
    GalleryUnavailable,
    FileTooLarge,
    PermissionDenied,
    UnsupportedFormat,
    Unknown,
}

sealed interface CameraUiState {
    data object Idle : CameraUiState

    data class PermissionRequired(
        val status: CameraPermissionStatus,
        val message: String,
    ) : CameraUiState

    data class PreviewReady(
        val flashMode: CameraFlashMode,
        val isFlashEnabled: Boolean = flashMode == CameraFlashMode.On,
    ) : CameraUiState

    data object Capturing : CameraUiState

    data class Captured(
        val image: CapturedImageModel,
    ) : CameraUiState

    data class Error(
        val message: String,
        val type: CameraErrorType,
    ) : CameraUiState
}
