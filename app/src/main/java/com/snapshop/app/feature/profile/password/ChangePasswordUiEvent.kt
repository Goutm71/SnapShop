package com.snapshop.app.feature.profile.password

sealed interface ChangePasswordUiEvent {
    data object NavigateBack : ChangePasswordUiEvent
    data class ShowToast(val message: String) : ChangePasswordUiEvent
}
