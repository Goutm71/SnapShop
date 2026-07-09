package com.snapshop.app.feature.auth.forgotpassword

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.snapshop.app.R
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.navigation.OTPVerification
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.remote.dto.VerifyOtpRequestDto
import com.snapshop.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class OtpVerificationViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<OTPVerification>()

    private val otpExpiresAtMillis: Long
        get() = savedStateHandle.get<Long>(KEY_OTP_EXPIRES_AT)
            ?: (System.currentTimeMillis() + AppConstants.OTP_EXPIRY_SECONDS * 1000L).also {
                savedStateHandle[KEY_OTP_EXPIRES_AT] = it
            }

    private val resendAvailableAtMillis: Long
        get() = savedStateHandle.get<Long>(KEY_RESEND_AVAILABLE_AT)
            ?: (System.currentTimeMillis() + AppConstants.OTP_RESEND_DELAY_SECONDS * 1000L).also {
                savedStateHandle[KEY_RESEND_AVAILABLE_AT] = it
            }

    private val _uiState = MutableStateFlow(
        OtpVerificationUiState(
            email = VerifyOtpRequestDto.displayContact(route.email, route.mobileNumber),
        ),
    )
    val uiState: StateFlow<OtpVerificationUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<OtpVerificationUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private var timerJob: Job? = null

    init {
        startCountdownTimer()
    }

    fun onAction(action: OtpVerificationUiAction) {
        when (action) {
            is OtpVerificationUiAction.OtpChanged -> {
                _uiState.update {
                    it.copy(
                        otp = action.otp.filter { char -> char.isDigit() }
                            .take(AppConstants.OTP_LENGTH),
                        errorMessage = null,
                    )
                }
            }
            OtpVerificationUiAction.VerifyClicked -> verifyOtp()
            OtpVerificationUiAction.ResendClicked -> resendOtp()
            OtpVerificationUiAction.BackClicked -> Unit
        }
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                updateTimerState()
                delay(TIMER_TICK_MS)
            }
        }
    }

    private fun updateTimerState() {
        val now = System.currentTimeMillis()
        val remainingSeconds = ((otpExpiresAtMillis - now) / 1000L).toInt().coerceAtLeast(0)
        val resendRemainingSeconds =
            ((resendAvailableAtMillis - now) / 1000L).toInt().coerceAtLeast(0)

        _uiState.update { state ->
            state.copy(
                remainingSeconds = remainingSeconds,
                resendRemainingSeconds = resendRemainingSeconds,
                isResendEnabled = resendRemainingSeconds <= 0 && !state.isResending,
            )
        }
    }

    private fun verifyOtp() {
        val state = _uiState.value
        if (state.otp.length != AppConstants.OTP_LENGTH) return

        if (state.remainingSeconds <= 0) {
            _uiState.update {
                it.copy(errorMessage = context.getString(R.string.otp_error_code_expired))
            }
            return
        }

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (
                val result = authRepository.verifyOtp(
                    email = route.email,
                    mobileNumber = route.mobileNumber,
                    otp = state.otp,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    sendEvent(OtpVerificationUiEvent.NavigateToHome)
                }
                is ApiResult.Error -> {
                    val failureCount = state.failureCount + 1
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            failureCount = failureCount,
                            otp = if (failureCount >= AppConstants.OTP_MAX_FAILURES) "" else it.otp,
                        )
                    }
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun resendOtp() {
        val state = _uiState.value
        if (!state.isResendEnabled || state.isResending) return

        viewModelScope.launch(dispatchers.io) {
            _uiState.update { it.copy(isResending = true, errorMessage = null) }

            when (
                val result = authRepository.resendOtp(
                    username = VerifyOtpRequestDto.resolveUsername(
                        route.email,
                        route.mobileNumber,
                    ),
                )
            ) {
                is ApiResult.Success -> {
                    val now = System.currentTimeMillis()
                    savedStateHandle[KEY_OTP_EXPIRES_AT] =
                        now + AppConstants.OTP_EXPIRY_SECONDS * 1000L
                    savedStateHandle[KEY_RESEND_AVAILABLE_AT] =
                        now + AppConstants.OTP_RESEND_DELAY_SECONDS * 1000L

                    _uiState.update {
                        it.copy(
                            isResending = false,
                            otp = "",
                            failureCount = 0,
                            errorMessage = null,
                        )
                    }
                    updateTimerState()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            errorMessage = result.message,
                        )
                    }
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

        private fun sendEvent(event: OtpVerificationUiEvent) {
        _uiEvent.sendUiEvent(event)
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val KEY_OTP_EXPIRES_AT = "otp_expires_at"
        private const val KEY_RESEND_AVAILABLE_AT = "resend_available_at"
        private const val TIMER_TICK_MS = 1_000L
    }
}
