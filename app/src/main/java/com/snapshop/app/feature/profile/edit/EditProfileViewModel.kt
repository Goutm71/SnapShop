package com.snapshop.app.feature.profile.edit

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
import android.net.Uri
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<EditProfileUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            profileRepository.getProfile().collect { result ->
                when (result) {
                    is ApiResult.Success -> {
                        val user = result.data
                        _uiState.update {
                            it.copy(
                                user = user,
                                name = user.name,
                                email = user.email,
                                mobileNumber = user.mobileNumber,
                                isLoading = false,
                                errorMessage = null,
                            )
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = result.message,
                            )
                        }
                    }
                    is ApiResult.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }

    fun onAction(action: EditProfileUiAction) {
        when (action) {
            is EditProfileUiAction.NameChanged -> {
                _uiState.update { it.copy(name = action.name, nameError = null) }
            }
            is EditProfileUiAction.EmailChanged -> {
                _uiState.update { it.copy(email = action.email, emailError = null) }
            }
            is EditProfileUiAction.MobileNumberChanged -> {
                _uiState.update {
                    it.copy(mobileNumber = action.mobileNumber, mobileNumberError = null)
                }
            }
            is EditProfileUiAction.ImageSelected -> {
                uploadProfileImage(action.imageUri)
            }
            EditProfileUiAction.AvatarClicked -> {
                sendEvent(EditProfileUiEvent.LaunchImagePicker)
            }
            EditProfileUiAction.SaveClicked -> saveChanges()
            EditProfileUiAction.CancelClicked -> Unit
        }
    }

    private fun uploadProfileImage(imageUri: Uri) {
        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isUploadingImage = true, errorMessage = null) }
            when (val result = profileRepository.updateProfileImage(imageUri)) {
                is ApiResult.Success -> {
                    val user = result.data
                    _uiState.update {
                        it.copy(
                            user = user,
                            isUploadingImage = false,
                        )
                    }
                    sendEvent(EditProfileUiEvent.ShowToast("Profile image updated"))
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isUploadingImage = false,
                            errorMessage = result.message,
                        )
                    }
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun saveChanges() {
        val name = _uiState.value.name.trim()
        val email = _uiState.value.email.trim()
        val mobileNumber = _uiState.value.mobileNumber.trim()

        var hasError = false
        if (name.isBlank()) {
            _uiState.update { it.copy(nameError = "Name is required") }
            hasError = true
        }
        if (email.isBlank()) {
            _uiState.update { it.copy(emailError = "Email is required") }
            hasError = true
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(emailError = "Invalid email address") }
            hasError = true
        }
        if (mobileNumber.isBlank()) {
            _uiState.update { it.copy(mobileNumberError = "Mobile number is required") }
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = profileRepository.updateProfile(name, email, mobileNumber)) {
                is ApiResult.Success -> {
                    val user = result.data
                    _uiState.update {
                        it.copy(
                            user = user,
                            name = user.name,
                            email = user.email,
                            mobileNumber = user.mobileNumber,
                            isSaving = false,
                        )
                    }
                    sendEvent(EditProfileUiEvent.ShowToast("Profile updated successfully"))
                    sendEvent(EditProfileUiEvent.NavigateBack)
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = result.message,
                        )
                    }
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun sendEvent(event: EditProfileUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
