package com.snapshop.app.feature.registration

data class RegistrationUiState(
    val fullName: String = "",
    val contact: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    val fullNameError: String? = null,
    val contactError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val termsError: String? = null,
    val isLoading: Boolean = false,
) {
    val isCreateAccountEnabled: Boolean = termsAccepted && !isLoading
}
