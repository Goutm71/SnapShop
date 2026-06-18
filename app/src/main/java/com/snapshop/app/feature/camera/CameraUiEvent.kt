package com.snapshop.app.feature.camera

sealed interface CameraUiEvent {
    data class NavigateToSearchScope(val imageUri: String) : CameraUiEvent
    data object NavigateBackHome : CameraUiEvent
    data object OpenAppSettings : CameraUiEvent
}
