package com.snapshop.app.feature.auth.forgotpassword

sealed interface ForgotPasswordUiEvent {
    data class NavigateToOtpVerification(
        val email: String,
        val mobileNumber: String,
        val sessionId: String,
    ) : ForgotPasswordUiEvent

    data object NavigateToLogin : ForgotPasswordUiEvent
    data object NavigateBack : ForgotPasswordUiEvent
}
