package com.snapshop.app.feature.registration

sealed interface RegistrationUiAction {
    data class FullNameChanged(val fullName: String) : RegistrationUiAction
    data class EmailChanged(val email: String) : RegistrationUiAction
    data class MobileNumberChanged(val mobileNumber: String) : RegistrationUiAction
    data class PasswordChanged(val password: String) : RegistrationUiAction
    data class TermsAcceptedChanged(val accepted: Boolean) : RegistrationUiAction
    data object CreateAccountClicked : RegistrationUiAction
    data object LoginClicked : RegistrationUiAction
    data object GoogleSignInClicked : RegistrationUiAction
    data object AppleSignInClicked : RegistrationUiAction
}
