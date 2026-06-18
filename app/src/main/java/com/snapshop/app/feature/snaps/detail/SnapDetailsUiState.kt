package com.snapshop.app.feature.snaps.detail

import com.snapshop.app.core.model.Snap

sealed interface SnapDetailsUiState {
    data object Loading : SnapDetailsUiState
    data class Success(val snap: Snap) : SnapDetailsUiState
    data class Error(val message: String) : SnapDetailsUiState
}
