package com.snapshop.app.feature.auth.forgotpassword

import android.util.Patterns

internal enum class ForgotPasswordFieldError {
    EMAIL_REQUIRED,
    EMAIL_INVALID,
}

internal object ForgotPasswordValidator {

    private fun isValidMobile(phone: String): Boolean {
        val cleaned = phone.replace(" ", "").replace("-", "")
        val digitsOnly = if (cleaned.startsWith("+")) cleaned.substring(1) else cleaned
        return digitsOnly.isNotEmpty() && digitsOnly.all { it.isDigit() } && digitsOnly.length in 7..15
    }

    fun validateEmail(email: String): ForgotPasswordFieldError? = when {
        email.isBlank() -> ForgotPasswordFieldError.EMAIL_REQUIRED
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && !isValidMobile(email.trim()) -> ForgotPasswordFieldError.EMAIL_INVALID
        else -> null
    }
}
