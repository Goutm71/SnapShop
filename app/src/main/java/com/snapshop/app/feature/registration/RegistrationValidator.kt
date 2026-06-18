package com.snapshop.app.feature.registration

import android.util.Patterns

internal enum class RegistrationFieldError {
    FULL_NAME_REQUIRED,
    EMAIL_REQUIRED,
    EMAIL_INVALID,
    MOBILE_NUMBER_REQUIRED,
    MOBILE_NUMBER_INVALID,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
    TERMS_REQUIRED,
}

internal object RegistrationValidator {

    private fun isValidMobile(phone: String): Boolean {
        val cleaned = phone.replace(" ", "").replace("-", "")
        val digitsOnly = if (cleaned.startsWith("+")) cleaned.substring(1) else cleaned
        return digitsOnly.isNotEmpty() && digitsOnly.all { it.isDigit() } && digitsOnly.length in 7..15
    }

    fun validateFullName(fullName: String): RegistrationFieldError? =
        if (fullName.isBlank()) RegistrationFieldError.FULL_NAME_REQUIRED else null

    fun validateEmail(email: String): RegistrationFieldError? = when {
        email.isBlank() -> RegistrationFieldError.EMAIL_REQUIRED
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> RegistrationFieldError.EMAIL_INVALID
        else -> null
    }

    fun validateMobileNumber(phone: String): RegistrationFieldError? = when {
        phone.isBlank() -> RegistrationFieldError.MOBILE_NUMBER_REQUIRED
        !isValidMobile(phone.trim()) -> RegistrationFieldError.MOBILE_NUMBER_INVALID
        else -> null
    }

    fun validatePassword(password: String): RegistrationFieldError? = when {
        password.isBlank() -> RegistrationFieldError.PASSWORD_REQUIRED
        password.length < 8 -> RegistrationFieldError.PASSWORD_TOO_SHORT
        else -> null
    }

    fun validateTerms(accepted: Boolean): RegistrationFieldError? =
        if (!accepted) RegistrationFieldError.TERMS_REQUIRED else null
}
