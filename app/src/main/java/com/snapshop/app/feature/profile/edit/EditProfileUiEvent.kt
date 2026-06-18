package com.snapshop.app.feature.profile.edit

sealed interface EditProfileUiEvent {
    data object NavigateBack : EditProfileUiEvent
    data object LaunchImagePicker : EditProfileUiEvent
    data class ShowToast(val message: String) : EditProfileUiEvent
}
