package com.snapshop.app.feature.splash

data class SplashUiState(
    val isLoading: Boolean = true,
)

sealed interface SplashUiAction {
    data object Start : SplashUiAction
}

sealed interface SplashUiEvent {
    data object NavigateToHome : SplashUiEvent
    data object NavigateToLogin : SplashUiEvent
}
