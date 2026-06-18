package com.snapshop.app.feature.auth.forgotpassword

import androidx.compose.runtime.Immutable
import com.snapshop.app.core.common.AppConstants

@Immutable
data class OtpVerificationUiState(
    val email: String = "",
    val otp: String = "",
    val remainingSeconds: Int = AppConstants.OTP_EXPIRY_SECONDS,
    val resendRemainingSeconds: Int = AppConstants.OTP_RESEND_DELAY_SECONDS,
    val isResendEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val errorMessage: String? = null,
    val failureCount: Int = 0,
) {
    val isVerifyEnabled: Boolean =
        otp.length == AppConstants.OTP_LENGTH && !isLoading
}
