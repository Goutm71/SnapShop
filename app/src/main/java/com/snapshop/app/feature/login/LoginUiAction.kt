package com.snapshop.app.feature.login

sealed interface LoginUiAction {
    data class EmailChanged(val email: String) : LoginUiAction
    data class PasswordChanged(val password: String) : LoginUiAction
    data object SignInClicked : LoginUiAction
    data object ForgotPasswordClicked : LoginUiAction
    data object SignUpClicked : LoginUiAction
    data object GoogleSignInClicked : LoginUiAction
    data object AppleSignInClicked : LoginUiAction
}
