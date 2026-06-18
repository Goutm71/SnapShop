package com.snapshop.app.feature.login

sealed interface LoginUiEvent {
    data object NavigateToHome : LoginUiEvent
    data object NavigateToForgotPassword : LoginUiEvent
    data object NavigateToRegister : LoginUiEvent
    data class ShowToast(val message: String) : LoginUiEvent
}
