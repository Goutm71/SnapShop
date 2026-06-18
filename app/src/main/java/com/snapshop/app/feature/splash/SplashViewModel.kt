package com.snapshop.app.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SplashUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        onAction(SplashUiAction.Start)
    }

    fun onAction(action: SplashUiAction) {
        when (action) {
            SplashUiAction.Start -> startSplashTimer()
        }
    }

    private fun startSplashTimer() {
        viewModelScope.launch(dispatchers.main) {
            _uiState.update { it.copy(isLoading = true) }
            delay(AppConstants.SPLASH_DURATION_MS)

            val isAuthenticated = authRepository.isAuthenticated.first()
            _uiState.update { it.copy(isLoading = false) }

            val event = if (isAuthenticated) {
                SplashUiEvent.NavigateToHome
            } else {
                SplashUiEvent.NavigateToLogin
            }
            _uiEvent.send(event)
        }
    }
}
