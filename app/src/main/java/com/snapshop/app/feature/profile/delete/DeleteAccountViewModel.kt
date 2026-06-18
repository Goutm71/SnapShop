package com.snapshop.app.feature.profile.delete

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
class DeleteAccountViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeleteAccountUiState())
    val uiState: StateFlow<DeleteAccountUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<DeleteAccountUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: DeleteAccountUiAction) {
        when (action) {
            is DeleteAccountUiAction.PasswordChanged -> {
                _uiState.update { it.copy(password = action.password, passwordError = null, errorMessage = null) }
            }
            DeleteAccountUiAction.DeleteClicked -> deleteAccount()
            DeleteAccountUiAction.BackClicked -> Unit
        }
    }

    private fun deleteAccount() {
        val password = _uiState.value.password.trim()
        if (password.isEmpty()) {
            _uiState.update { it.copy(passwordError = "Password cannot be empty") }
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }
            val result = profileRepository.deleteAccount(password)
            viewModelScope.launch(dispatchers.main) {
                _uiState.update { it.copy(isDeleting = false) }
                when (result) {
                    is ApiResult.Success -> {
                        sendEvent(DeleteAccountUiEvent.NavigateToSplash)
                    }
                    is ApiResult.Error -> {
                        _uiState.update { it.copy(errorMessage = result.message) }
                        sendEvent(DeleteAccountUiEvent.ShowError(result.message ?: "Failed to delete account"))
                    }
                    is ApiResult.Loading -> {
                        // Handled by isDeleting = true
                    }
                }
            }
        }
    }

        private fun sendEvent(event: DeleteAccountUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
