package com.snapshop.app.feature.auth.forgotpassword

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
class ForgotPasswordViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ForgotPasswordUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: ForgotPasswordUiAction) {
        when (action) {
            is ForgotPasswordUiAction.EmailChanged -> {
                _uiState.update {
                    it.copy(
                        email = action.email,
                        emailError = null,
                        errorMessage = null,
                        successMessage = null,
                    )
                }
            }
            ForgotPasswordUiAction.SendResetLinkClicked -> sendResetLink()
            ForgotPasswordUiAction.SignInClicked -> sendEvent(ForgotPasswordUiEvent.NavigateToLogin)
            ForgotPasswordUiAction.BackClicked -> Unit
        }
    }

    private fun sendResetLink() {
        val state = _uiState.value
        val emailError = ForgotPasswordValidator.validateEmail(state.email)?.toMessage()

        if (emailError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    errorMessage = null,
                    successMessage = null,
                )
            }
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }

            when (
                val result = authRepository.forgotPassword(
                    ContactInputHelper.formatRegistrationUsernameForApi(state.email.trim()),
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendEvent(
                        ForgotPasswordUiEvent.NavigateToOtpVerification(
                            email = result.data.email,
                            mobileNumber = result.data.mobileNumber,
                            sessionId = result.data.sessionId,
                        ),
                    )
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                        )
                    }
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun ForgotPasswordFieldError.toMessage(): String = when (this) {
        ForgotPasswordFieldError.EMAIL_REQUIRED ->
            context.getString(R.string.forgot_password_error_email_required)
        ForgotPasswordFieldError.EMAIL_INVALID ->
            context.getString(R.string.forgot_password_error_email_invalid)
    }

        private fun sendEvent(event: ForgotPasswordUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
