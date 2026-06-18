package com.snapshop.app.feature.login

import android.util.Patterns

internal enum class LoginFieldError {
    EMAIL_REQUIRED,
    EMAIL_INVALID,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
}

internal object LoginValidator {

    private fun isValidMobile(phone: String): Boolean {
        val cleaned = phone.replace(" ", "").replace("-", "")
        val digitsOnly = if (cleaned.startsWith("+")) cleaned.substring(1) else cleaned
        return digitsOnly.isNotEmpty() && digitsOnly.all { it.isDigit() } && digitsOnly.length in 7..15
    }

    fun validateEmail(email: String): LoginFieldError? = when {
        email.isBlank() -> LoginFieldError.EMAIL_REQUIRED
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && !isValidMobile(email.trim()) -> LoginFieldError.EMAIL_INVALID
        else -> null
    }

    fun validatePassword(password: String): LoginFieldError? = when {
        password.isBlank() -> LoginFieldError.PASSWORD_REQUIRED
        password.length < 8 -> LoginFieldError.PASSWORD_TOO_SHORT
        else -> null
    }
}
