package com.snapshop.app.feature.registration

import android.util.Patterns

internal enum class RegistrationFieldError {
    FULL_NAME_REQUIRED,
    CONTACT_REQUIRED,
    CONTACT_INVALID,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
    CONFIRM_PASSWORD_REQUIRED,
    CONFIRM_PASSWORD_MISMATCH,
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

    fun validateContact(contact: String): RegistrationFieldError? = when {
        contact.isBlank() -> RegistrationFieldError.CONTACT_REQUIRED
        !Patterns.EMAIL_ADDRESS.matcher(contact.trim()).matches() &&
            !isValidMobile(contact.trim()) -> RegistrationFieldError.CONTACT_INVALID
        else -> null
    }

    fun validatePassword(password: String): RegistrationFieldError? = when {
        password.isBlank() -> RegistrationFieldError.PASSWORD_REQUIRED
        password.length < 8 -> RegistrationFieldError.PASSWORD_TOO_SHORT
        else -> null
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): RegistrationFieldError? =
        when {
            confirmPassword.isBlank() -> RegistrationFieldError.CONFIRM_PASSWORD_REQUIRED
            password != confirmPassword -> RegistrationFieldError.CONFIRM_PASSWORD_MISMATCH
            else -> null
        }

    fun validateTerms(accepted: Boolean): RegistrationFieldError? =
        if (!accepted) RegistrationFieldError.TERMS_REQUIRED else null
}
