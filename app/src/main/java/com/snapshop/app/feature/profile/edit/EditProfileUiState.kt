package com.snapshop.app.feature.profile.edit

import androidx.compose.runtime.Immutable
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.model.User

enum class EditProfileOtpTarget {
    Email,
    Mobile,
}

@Immutable
data class EditProfileUiState(
    val user: User? = null,
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val originalEmail: String = "",
    val originalMobileApiValue: String = "",
    val verifiedEmail: String = "",
    val verifiedMobileApiValue: String = "",
    val isEmailVerified: Boolean = false,
    val isMobileVerified: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingImage: Boolean = false,
    val errorMessage: String? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val mobileNumberError: String? = null,
    val showOtpSheet: Boolean = false,
    val otpTarget: EditProfileOtpTarget = EditProfileOtpTarget.Email,
    val otp: String = "",
    val otpRemainingSeconds: Int = AppConstants.OTP_EXPIRY_SECONDS,
    val isSendingOtp: Boolean = false,
    val isVerifyingOtp: Boolean = false,
    val otpErrorMessage: String? = null,
) {
    val isEmailValid: Boolean
        get() = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    val showEmailVerifyButton: Boolean
        get() = email.isNotBlank() && isEmailValid && !isEmailVerified

    val showMobileVerifyButton: Boolean
        get() = mobileNumber.isNotBlank() && !isMobileVerified

    val showVerificationPrompt: Boolean
        get() = !isEmailVerified || !isMobileVerified

    val canUpdateProfile: Boolean
        get() = name.isNotBlank() &&
            email.isNotBlank() &&
            mobileNumber.isNotBlank() &&
            isEmailValid &&
            isEmailVerified &&
            isMobileVerified &&
            !isSaving &&
            !isUploadingImage

    val isOtpVerifyEnabled: Boolean
        get() = otp.length == AppConstants.OTP_LENGTH && !isVerifyingOtp

    val otpContactLabel: String
        get() = when (otpTarget) {
            EditProfileOtpTarget.Email -> email.trim()
            EditProfileOtpTarget.Mobile -> mobileNumber.trim()
        }
}
