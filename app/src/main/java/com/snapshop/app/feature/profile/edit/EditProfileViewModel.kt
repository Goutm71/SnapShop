package com.snapshop.app.feature.profile.edit

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.common.ContactInputHelper
import com.snapshop.app.core.common.sendUiEvent
import com.snapshop.app.core.model.User
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.AuthRepository
import com.snapshop.app.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<EditProfileUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private var otpTimerJob: Job? = null
    private var otpExpiresAtMillis: Long = 0L

    init {
        loadProfile()
    }

    private fun loadProfile() {
        profileRepository.cachedProfile()?.let { cached ->
            applyUser(cached)
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            profileRepository.getProfile().collect { result ->
                when (result) {
                    is ApiResult.Success -> applyUser(result.data)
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

    private fun applyUser(user: User) {
        val parsedPhone = ContactInputHelper.parseStoredPhone(user.mobileNumber)
        val nationalNumber = parsedPhone?.nationalNumber ?: user.mobileNumber
        val emailVerified = user.email.isNotBlank() && user.isVerified
        val mobileVerified = user.mobileNumber.isNotBlank()

        _uiState.update {
            it.copy(
                user = user,
                name = user.name,
                email = user.email,
                mobileNumber = nationalNumber,
                originalEmail = user.email,
                originalMobileApiValue = user.mobileNumber,
                verifiedEmail = if (emailVerified) user.email else "",
                verifiedMobileApiValue = if (mobileVerified) user.mobileNumber else "",
                isEmailVerified = emailVerified,
                isMobileVerified = mobileVerified,
                isLoading = false,
                errorMessage = null,
            )
        }
    }

    fun onAction(action: EditProfileUiAction) {
        when (action) {
            is EditProfileUiAction.NameChanged -> {
                _uiState.update { it.copy(name = action.name, nameError = null) }
            }
            is EditProfileUiAction.EmailChanged -> {
                _uiState.update { state ->
                    val trimmed = action.email
                    val verified = trimmed.equals(state.verifiedEmail, ignoreCase = true) &&
                        state.verifiedEmail.isNotBlank()
                    state.copy(
                        email = trimmed,
                        emailError = null,
                        isEmailVerified = verified,
                    )
                }
            }
            is EditProfileUiAction.MobileNumberChanged -> {
                _uiState.update { state ->
                    state.copy(
                        mobileNumber = action.mobileNumber,
                        mobileNumberError = null,
                        isMobileVerified = isMobileVerified(
                            nationalNumber = action.mobileNumber,
                            state = state,
                        ),
                    )
                }
            }
            is EditProfileUiAction.ImageSelected -> uploadProfileImage(action.imageUri)
            is EditProfileUiAction.OtpChanged -> {
                _uiState.update {
                    it.copy(
                        otp = action.otp.filter(Char::isDigit).take(AppConstants.OTP_LENGTH),
                        otpErrorMessage = null,
                    )
                }
            }
            EditProfileUiAction.AvatarClicked -> sendEvent(EditProfileUiEvent.LaunchImagePicker)
            EditProfileUiAction.VerifyEmailClicked -> startVerification(EditProfileOtpTarget.Email)
            EditProfileUiAction.VerifyMobileClicked -> startVerification(EditProfileOtpTarget.Mobile)
            EditProfileUiAction.VerifyOtpClicked -> verifyOtp()
            EditProfileUiAction.DismissOtpSheet -> closeOtpSheet()
            EditProfileUiAction.SaveClicked -> saveChanges()
            EditProfileUiAction.BackClicked -> Unit
        }
    }

    private fun isMobileVerified(
        nationalNumber: String,
        state: EditProfileUiState,
    ): Boolean {
        if (nationalNumber.isBlank()) return false
        val apiValue = ContactInputHelper.formatMobileForApi(nationalNumber)
        return apiValue == state.verifiedMobileApiValue && state.verifiedMobileApiValue.isNotBlank()
    }

    private fun startVerification(target: EditProfileOtpTarget) {
        val state = _uiState.value
        when (target) {
            EditProfileOtpTarget.Email -> {
                val email = state.email.trim()
                if (email.isBlank()) {
                    _uiState.update { it.copy(emailError = "Email is required") }
                    return
                }
                if (!state.isEmailValid) {
                    _uiState.update { it.copy(emailError = "Enter a valid email address") }
                    return
                }
            }
            EditProfileOtpTarget.Mobile -> {
                val nationalNumber = state.mobileNumber.trim()
                if (nationalNumber.isBlank()) {
                    _uiState.update { it.copy(mobileNumberError = "Mobile number is required") }
                    return
                }
            }
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update {
                it.copy(
                    isSendingOtp = true,
                    otpErrorMessage = null,
                    otpTarget = target,
                )
            }

            val contact = when (target) {
                EditProfileOtpTarget.Email -> state.email.trim()
                EditProfileOtpTarget.Mobile -> ContactInputHelper.formatMobileForApi(
                    state.mobileNumber.trim(),
                )
            }

            when (val result = authRepository.resendOtp(contact)) {
                is ApiResult.Success -> {
                    otpExpiresAtMillis = System.currentTimeMillis() +
                        AppConstants.OTP_EXPIRY_SECONDS * 1000L
                    _uiState.update {
                        it.copy(
                            isSendingOtp = false,
                            showOtpSheet = true,
                            otp = "",
                            otpRemainingSeconds = AppConstants.OTP_EXPIRY_SECONDS,
                            otpErrorMessage = null,
                        )
                    }
                    startOtpTimer()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSendingOtp = false,
                            errorMessage = result.message,
                        )
                    }
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun verifyOtp() {
        val state = _uiState.value
        if (state.otp.length != AppConstants.OTP_LENGTH) return

        if (state.otpRemainingSeconds <= 0) {
            _uiState.update { it.copy(otpErrorMessage = "Code expired") }
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }

            val emailContact = when (state.otpTarget) {
                EditProfileOtpTarget.Email -> state.email.trim()
                EditProfileOtpTarget.Mobile -> ""
            }
            val mobileContact = when (state.otpTarget) {
                EditProfileOtpTarget.Email -> ""
                EditProfileOtpTarget.Mobile -> ContactInputHelper.formatMobileForApi(
                    state.mobileNumber.trim(),
                )
            }

            when (
                val result = authRepository.verifyOtp(
                    email = emailContact,
                    mobileNumber = mobileContact,
                    otp = state.otp,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update { current ->
                        when (current.otpTarget) {
                            EditProfileOtpTarget.Email -> current.copy(
                                isVerifyingOtp = false,
                                isEmailVerified = true,
                                verifiedEmail = current.email.trim(),
                                showOtpSheet = false,
                                otp = "",
                                otpErrorMessage = null,
                            )
                            EditProfileOtpTarget.Mobile -> {
                                val apiMobile = ContactInputHelper.formatMobileForApi(
                                    current.mobileNumber.trim(),
                                )
                                current.copy(
                                    isVerifyingOtp = false,
                                    isMobileVerified = true,
                                    verifiedMobileApiValue = apiMobile,
                                    showOtpSheet = false,
                                    otp = "",
                                    otpErrorMessage = null,
                                )
                            }
                        }
                    }
                    stopOtpTimer()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            otpErrorMessage = result.message,
                        )
                    }
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun closeOtpSheet() {
        stopOtpTimer()
        _uiState.update {
            it.copy(
                showOtpSheet = false,
                otp = "",
                otpErrorMessage = null,
                isVerifyingOtp = false,
                isSendingOtp = false,
            )
        }
    }

    private fun startOtpTimer() {
        otpTimerJob?.cancel()
        otpTimerJob = viewModelScope.launch {
            while (isActive) {
                val remaining = ((otpExpiresAtMillis - System.currentTimeMillis()) / 1000L)
                    .toInt()
                    .coerceAtLeast(0)
                _uiState.update { it.copy(otpRemainingSeconds = remaining) }
                if (remaining <= 0) break
                delay(TIMER_TICK_MS)
            }
        }
    }

    private fun stopOtpTimer() {
        otpTimerJob?.cancel()
        otpTimerJob = null
    }

    private fun uploadProfileImage(imageUri: Uri) {
        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isUploadingImage = true, errorMessage = null) }
            when (val result = profileRepository.updateProfileImage(imageUri)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            user = result.data,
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
        val state = _uiState.value
        if (!state.canUpdateProfile) {
            if (!state.isEmailVerified) {
                _uiState.update { it.copy(emailError = "Verify your email to continue") }
            } else if (!state.isMobileVerified) {
                _uiState.update { it.copy(mobileNumberError = "Verify your mobile number to continue") }
            }
            return
        }

        val name = state.name.trim()
        val email = state.email.trim()
        val nationalNumber = state.mobileNumber.trim()
        val mobileNumber = ContactInputHelper.formatMobileForApi(nationalNumber)

        var hasError = false
        if (name.isBlank()) {
            _uiState.update { it.copy(nameError = "Name is required") }
            hasError = true
        }
        if (email.isBlank()) {
            _uiState.update { it.copy(emailError = "Email is required") }
            hasError = true
        } else if (!state.isEmailValid) {
            _uiState.update { it.copy(emailError = "Enter a valid email address") }
            hasError = true
        }
        if (nationalNumber.isBlank()) {
            _uiState.update { it.copy(mobileNumberError = "Mobile number is required") }
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = profileRepository.updateProfile(name, email, mobileNumber)) {
                is ApiResult.Success -> {
                    val user = result.data
                    applyUser(user.copy(isVerified = true))
                    _uiState.update { it.copy(isSaving = false) }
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

    override fun onCleared() {
        stopOtpTimer()
        super.onCleared()
    }

    companion object {
        private const val TIMER_TICK_MS = 1_000L
    }
}
