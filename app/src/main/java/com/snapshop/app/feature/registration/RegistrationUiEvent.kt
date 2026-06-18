package com.snapshop.app.feature.registration

sealed interface RegistrationUiEvent {
    data class ShowToast(val message: String) : RegistrationUiEvent
    data class NavigateToOtpVerification(
        val email: String,
        val mobileNumber: String,
    ) : RegistrationUiEvent
    data object NavigateToLogin : RegistrationUiEvent
}
