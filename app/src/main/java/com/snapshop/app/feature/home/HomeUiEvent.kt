package com.snapshop.app.feature.home

sealed interface HomeUiEvent {
    data object NavigateToCamera : HomeUiEvent
    data object NavigateToSubscription : HomeUiEvent
    data object LaunchGalleryPicker : HomeUiEvent
    data class NavigateToConfirmPhoto(val imageUri: String) : HomeUiEvent
    data class ShowToast(val message: String) : HomeUiEvent
}
