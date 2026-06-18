package com.snapshop.app.feature.auth.forgotpassword

sealed interface OtpVerificationUiEvent {
    data object NavigateToHome : OtpVerificationUiEvent
    data object NavigateBack : OtpVerificationUiEvent
}
