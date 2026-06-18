package com.snapshop.app.feature.profile.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
class ChangePasswordViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ChangePasswordUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: ChangePasswordUiAction) {
        when (action) {
            is ChangePasswordUiAction.CurrentPasswordChanged -> {
                _uiState.update { it.copy(currentPassword = action.value, currentPasswordError = null, generalError = null) }
            }
            is ChangePasswordUiAction.NewPasswordChanged -> {
                _uiState.update { it.copy(newPassword = action.value, newPasswordError = null, generalError = null) }
            }
            is ChangePasswordUiAction.ConfirmPasswordChanged -> {
                _uiState.update { it.copy(confirmPassword = action.value, confirmPasswordError = null, generalError = null) }
            }
            ChangePasswordUiAction.BackClicked -> Unit
            ChangePasswordUiAction.UpdateClicked -> updatePassword()
        }
    }

    private fun updatePassword() {
        val state = _uiState.value
        val currentPassword = state.currentPassword.trim()
        val newPassword = state.newPassword.trim()
        val confirmPassword = state.confirmPassword.trim()

        var hasError = false
        if (currentPassword.isEmpty()) {
            _uiState.update { it.copy(currentPasswordError = "Current password cannot be empty") }
            hasError = true
        }
        if (newPassword.isEmpty()) {
            _uiState.update { it.copy(newPasswordError = "New password cannot be empty") }
            hasError = true
        } else if (computeStrength(newPassword) < 4) {
            _uiState.update { it.copy(newPasswordError = "New password does not meet requirements") }
            hasError = true
        }
        if (confirmPassword.isEmpty()) {
            _uiState.update { it.copy(confirmPasswordError = "Please confirm your new password") }
            hasError = true
        } else if (newPassword != confirmPassword) {
            _uiState.update { it.copy(confirmPasswordError = "Passwords do not match") }
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isUpdating = true) }
            val result = profileRepository.changePassword(
                currentPassword = currentPassword,
                newPassword = newPassword,
                confirmPassword = confirmPassword
            )
            viewModelScope.launch(dispatchers.main) {
                _uiState.update { it.copy(isUpdating = false) }
                when (result) {
                    is ApiResult.Success -> {
                        sendEvent(ChangePasswordUiEvent.ShowToast("Password changed successfully"))
                        sendEvent(ChangePasswordUiEvent.NavigateBack)
                    }
                    is ApiResult.Error -> {
                        _uiState.update { it.copy(generalError = result.message) }
                        sendEvent(ChangePasswordUiEvent.ShowToast(result.message ?: "Failed to change password"))
                    }
                    is ApiResult.Loading -> {
                        // Handled by isUpdating
                    }
                }
            }
        }
    }

    fun computeStrength(password: String): Int {
        if (password.isEmpty()) return 0
        var strength = 0
        if (password.length >= 8) strength++
        if (password.any { it.isUpperCase() }) strength++
        if (password.any { it.isDigit() }) strength++
        if (password.any { !it.isLetterOrDigit() }) strength++
        return strength
    }

        private fun sendEvent(event: ChangePasswordUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
