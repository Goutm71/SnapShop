package com.snapshop.app.feature.profile.password

sealed interface ChangePasswordUiAction {
    data class CurrentPasswordChanged(val value: String) : ChangePasswordUiAction
    data class NewPasswordChanged(val value: String) : ChangePasswordUiAction
    data class ConfirmPasswordChanged(val value: String) : ChangePasswordUiAction
    data object UpdateClicked : ChangePasswordUiAction
    data object BackClicked : ChangePasswordUiAction
}
