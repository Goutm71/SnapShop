package com.snapshop.app.feature.camera.confirm

sealed interface ConfirmPhotoUiEvent {
    data object NavigateBackToCamera : ConfirmPhotoUiEvent
    data object NavigateRetakeToCamera : ConfirmPhotoUiEvent
    data class NavigateToSearching(
        val imageUri: String,
    ) : ConfirmPhotoUiEvent
}
