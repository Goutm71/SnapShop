package com.snapshop.app.feature.auth.forgotpassword

import com.snapshop.app.core.common.AppConstants

internal enum class ResetPasswordFieldError {
    NEW_PASSWORD_REQUIRED,
    NEW_PASSWORD_TOO_SHORT,
    CONFIRM_PASSWORD_REQUIRED,
    PASSWORDS_DO_NOT_MATCH,
    SAME_AS_CURRENT_PASSWORD,
}

internal object ResetPasswordValidator {

    fun validateNewPassword(password: String): ResetPasswordFieldError? = when {
        password.isBlank() -> ResetPasswordFieldError.NEW_PASSWORD_REQUIRED
        password.length < 8 -> ResetPasswordFieldError.NEW_PASSWORD_TOO_SHORT
        password == AppConstants.MOCK_CURRENT_PASSWORD -> ResetPasswordFieldError.SAME_AS_CURRENT_PASSWORD
        else -> null
    }

    fun validateConfirmPassword(
        newPassword: String,
        confirmPassword: String,
    ): ResetPasswordFieldError? = when {
        confirmPassword.isBlank() -> ResetPasswordFieldError.CONFIRM_PASSWORD_REQUIRED
        newPassword != confirmPassword -> ResetPasswordFieldError.PASSWORDS_DO_NOT_MATCH
        else -> null
    }
}
