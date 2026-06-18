package com.snapshop.app.feature.camera

sealed interface CameraUiAction {
    data object Initialize : CameraUiAction
    data object RequestPermission : CameraUiAction
    data class PermissionResult(
        val isGranted: Boolean,
        val shouldShowRationale: Boolean,
    ) : CameraUiAction
    data object OpenSettings : CameraUiAction
    data object PreviewBound : CameraUiAction
    data class PreviewBindFailed(val message: String) : CameraUiAction
    data object CapturePhoto : CameraUiAction
    data object ToggleFlash : CameraUiAction
    data object OpenGallery : CameraUiAction
    data class GalleryImageSelected(val uri: android.net.Uri?) : CameraUiAction
    data object Close : CameraUiAction
    data object Retry : CameraUiAction
}
