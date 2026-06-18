package com.snapshop.app.feature.home

import com.snapshop.app.core.model.User

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Success(
        val user: User,
    ) : HomeUiState

    data class Error(
        val message: String,
    ) : HomeUiState
}
