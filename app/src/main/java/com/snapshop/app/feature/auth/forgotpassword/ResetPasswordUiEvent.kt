package com.snapshop.app.feature.auth.forgotpassword

sealed interface ResetPasswordUiEvent {
    data object NavigateToLogin : ResetPasswordUiEvent
    data object NavigateBack : ResetPasswordUiEvent
}
