package com.snapshop.app.feature.auth.forgotpassword

sealed interface ForgotPasswordUiAction {
    data class EmailChanged(val email: String) : ForgotPasswordUiAction
    data object SendResetLinkClicked : ForgotPasswordUiAction
    data object SignInClicked : ForgotPasswordUiAction
    data object BackClicked : ForgotPasswordUiAction
}
