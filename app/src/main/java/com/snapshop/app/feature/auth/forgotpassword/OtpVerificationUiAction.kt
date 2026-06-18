package com.snapshop.app.feature.auth.forgotpassword

sealed interface OtpVerificationUiAction {
    data class OtpChanged(val otp: String) : OtpVerificationUiAction
    data object VerifyClicked : OtpVerificationUiAction
    data object ResendClicked : OtpVerificationUiAction
    data object BackClicked : OtpVerificationUiAction
}
