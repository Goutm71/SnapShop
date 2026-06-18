package com.snapshop.app.feature.auth.forgotpassword

sealed interface ResetPasswordUiAction {
    data class NewPasswordChanged(val password: String) : ResetPasswordUiAction
    data class ConfirmPasswordChanged(val password: String) : ResetPasswordUiAction
    data object SaveClicked : ResetPasswordUiAction
    data object BackClicked : ResetPasswordUiAction
}
