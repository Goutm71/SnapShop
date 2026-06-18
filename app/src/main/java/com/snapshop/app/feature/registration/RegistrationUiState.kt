package com.snapshop.app.feature.registration

data class RegistrationUiState(
    val fullName: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val password: String = "",
    val termsAccepted: Boolean = false,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val mobileNumberError: String? = null,
    val passwordError: String? = null,
    val termsError: String? = null,
    val isLoading: Boolean = false,
) {
    val isCreateAccountEnabled: Boolean = termsAccepted && !isLoading
}
