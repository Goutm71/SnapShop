package com.snapshop.app.feature.login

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
class LoginViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<LoginUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: LoginUiAction) {
        when (action) {
            is LoginUiAction.EmailChanged -> {
                _uiState.update {
                    it.copy(
                        email = action.email,
                        emailError = null,
                    )
                }
            }
            is LoginUiAction.PasswordChanged -> {
                _uiState.update {
                    it.copy(
                        password = action.password,
                        passwordError = null,
                    )
                }
            }
            LoginUiAction.SignInClicked -> signIn()
            LoginUiAction.ForgotPasswordClicked -> sendEvent(LoginUiEvent.NavigateToForgotPassword)
            LoginUiAction.SignUpClicked -> sendEvent(LoginUiEvent.NavigateToRegister)
            LoginUiAction.GoogleSignInClicked,
            LoginUiAction.AppleSignInClicked,
            -> {
                sendEvent(
                    LoginUiEvent.ShowToast(
                        context.getString(R.string.login_error_social_unavailable),
                    ),
                )
            }
        }
    }

    private fun signIn() {
        val state = _uiState.value
        val emailError = LoginValidator.validateEmail(state.email)?.toMessage()
        val passwordError = LoginValidator.validatePassword(state.password)?.toMessage()

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                )
            }
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isLoading = true) }

            when (
                val result = authRepository.login(
                    username = ContactInputHelper.formatUsernameForApi(state.email),
                    password = state.password,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendEvent(LoginUiEvent.NavigateToHome)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendEvent(LoginUiEvent.ShowToast(result.message))
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun LoginFieldError.toMessage(): String = when (this) {
        LoginFieldError.EMAIL_REQUIRED -> context.getString(R.string.login_error_email_required)
        LoginFieldError.EMAIL_INVALID -> context.getString(R.string.login_error_email_invalid)
        LoginFieldError.PASSWORD_REQUIRED -> context.getString(R.string.login_error_password_required)
        LoginFieldError.PASSWORD_TOO_SHORT -> context.getString(R.string.login_error_password_too_short)
    }

    private fun sendEvent(event: LoginUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
