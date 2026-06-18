package com.snapshop.app.feature.auth.forgotpassword

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.snapshop.app.R
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.navigation.ResetPassword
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
class ResetPasswordViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val username = savedStateHandle.toRoute<ResetPassword>().username

    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ResetPasswordUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: ResetPasswordUiAction) {
        when (action) {
            is ResetPasswordUiAction.NewPasswordChanged -> {
                _uiState.update {
                    it.copy(
                        newPassword = action.password,
                        newPasswordError = null,
                        errorMessage = null,
                    )
                }
            }
            is ResetPasswordUiAction.ConfirmPasswordChanged -> {
                _uiState.update {
                    it.copy(
                        confirmPassword = action.password,
                        confirmPasswordError = null,
                        errorMessage = null,
                    )
                }
            }
            ResetPasswordUiAction.SaveClicked -> savePassword()
            ResetPasswordUiAction.BackClicked -> Unit
        }
    }

    private fun savePassword() {
        val state = _uiState.value
        val newPasswordError = ResetPasswordValidator.validateNewPassword(state.newPassword)?.toMessage()
        val confirmPasswordError = ResetPasswordValidator.validateConfirmPassword(
            newPassword = state.newPassword,
            confirmPassword = state.confirmPassword,
        )?.toMessage()

        if (newPasswordError != null || confirmPasswordError != null) {
            _uiState.update {
                it.copy(
                    newPasswordError = newPasswordError,
                    confirmPasswordError = confirmPasswordError,
                    errorMessage = null,
                )
            }
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (
                val result = authRepository.resetPassword(
                    username = username,
                    password = state.newPassword,
                    confirmPassword = state.confirmPassword,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendEvent(ResetPasswordUiEvent.NavigateToLogin)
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

    private fun ResetPasswordFieldError.toMessage(): String = when (this) {
        ResetPasswordFieldError.NEW_PASSWORD_REQUIRED ->
            context.getString(R.string.reset_password_error_new_required)
        ResetPasswordFieldError.NEW_PASSWORD_TOO_SHORT ->
            context.getString(R.string.reset_password_error_too_short)
        ResetPasswordFieldError.CONFIRM_PASSWORD_REQUIRED ->
            context.getString(R.string.reset_password_error_confirm_required)
        ResetPasswordFieldError.PASSWORDS_DO_NOT_MATCH ->
            context.getString(R.string.reset_password_error_mismatch)
        ResetPasswordFieldError.SAME_AS_CURRENT_PASSWORD ->
            context.getString(R.string.reset_password_error_same_as_current)
    }

        private fun sendEvent(event: ResetPasswordUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
