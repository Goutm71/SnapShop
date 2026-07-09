package com.snapshop.app.feature.registration

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.R
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.ContactInputHelper
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<RegistrationUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: RegistrationUiAction) {
        when (action) {
            is RegistrationUiAction.FullNameChanged -> {
                _uiState.update {
                    it.copy(
                        fullName = action.fullName,
                        fullNameError = null,
                    )
                }
            }
            is RegistrationUiAction.ContactChanged -> {
                _uiState.update {
                    it.copy(
                        contact = action.contact,
                        contactError = null,
                    )
                }
            }
            is RegistrationUiAction.PasswordChanged -> {
                _uiState.update {
                    it.copy(
                        password = action.password,
                        passwordError = null,
                    )
                }
            }
            is RegistrationUiAction.ConfirmPasswordChanged -> {
                _uiState.update {
                    it.copy(
                        confirmPassword = action.confirmPassword,
                        confirmPasswordError = null,
                    )
                }
            }
            is RegistrationUiAction.TermsAcceptedChanged -> {
                _uiState.update {
                    it.copy(
                        termsAccepted = action.accepted,
                        termsError = null,
                    )
                }
            }
            RegistrationUiAction.CreateAccountClicked -> createAccount()
            RegistrationUiAction.LoginClicked -> sendEvent(RegistrationUiEvent.NavigateToLogin)
            RegistrationUiAction.GoogleSignInClicked,
            RegistrationUiAction.AppleSignInClicked,
            -> {
                sendEvent(
                    RegistrationUiEvent.ShowToast(
                        context.getString(R.string.registration_error_social_unavailable),
                    ),
                )
            }
        }
    }

    private fun createAccount() {
        val state = _uiState.value
        val fullNameError = RegistrationValidator.validateFullName(state.fullName)?.toMessage()
        val contactError = RegistrationValidator.validateContact(state.contact)?.toMessage()
        val passwordError = RegistrationValidator.validatePassword(state.password)?.toMessage()
        val confirmPasswordError = RegistrationValidator.validateConfirmPassword(
            password = state.password,
            confirmPassword = state.confirmPassword,
        )?.toMessage()
        val termsError = RegistrationValidator.validateTerms(state.termsAccepted)?.toMessage()

        if (
            fullNameError != null ||
            contactError != null ||
            passwordError != null ||
            confirmPasswordError != null ||
            termsError != null
        ) {
            _uiState.update {
                it.copy(
                    fullNameError = fullNameError,
                    contactError = contactError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    termsError = termsError,
                )
            }
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isLoading = true) }

            val username = ContactInputHelper.formatRegistrationUsernameForApi(state.contact.trim())

            when (
                val result = authRepository.register(
                    fullName = state.fullName.trim(),
                    username = username,
                    password = state.password,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendEvent(RegistrationUiEvent.ShowToast(result.data.message))
                    sendEvent(
                        RegistrationUiEvent.NavigateToOtpVerification(
                            email = result.data.email,
                            mobileNumber = result.data.mobileNumber,
                        ),
                    )
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendEvent(RegistrationUiEvent.ShowToast(result.message))
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun RegistrationFieldError.toMessage(): String = when (this) {
        RegistrationFieldError.FULL_NAME_REQUIRED ->
            context.getString(R.string.registration_error_full_name_required)
        RegistrationFieldError.CONTACT_REQUIRED ->
            context.getString(R.string.registration_error_contact_required)
        RegistrationFieldError.CONTACT_INVALID ->
            context.getString(R.string.registration_error_contact_invalid)
        RegistrationFieldError.PASSWORD_REQUIRED ->
            context.getString(R.string.registration_error_password_required)
        RegistrationFieldError.PASSWORD_TOO_SHORT ->
            context.getString(R.string.registration_error_password_too_short)
        RegistrationFieldError.CONFIRM_PASSWORD_REQUIRED ->
            context.getString(R.string.registration_error_confirm_password_required)
        RegistrationFieldError.CONFIRM_PASSWORD_MISMATCH ->
            context.getString(R.string.registration_error_confirm_password_mismatch)
        RegistrationFieldError.TERMS_REQUIRED ->
            context.getString(R.string.registration_error_terms_required)
    }

    private fun sendEvent(event: RegistrationUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
