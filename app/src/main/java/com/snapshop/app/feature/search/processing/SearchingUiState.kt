package com.snapshop.app.feature.search.processing

import android.net.Uri

enum class SearchingErrorType {
    UploadFailed,
    SearchFailed,
    NetworkError,
    Timeout,
    Unknown,
}

sealed interface SearchingUiState {
    data object Idle : SearchingUiState

    data class Processing(
        val imageUri: Uri?,
        val progress: Int,
        val totalSteps: Int = TOTAL_STEPS,
        val currentStep: String,
        val searchCountUsed: Int = 0,
        val searchCountTotal: Int = 10,
    ) : SearchingUiState

    data class Success(
        val resultId: String,
    ) : SearchingUiState

    data object NoMatch : SearchingUiState

    data class Error(
        val message: String,
        val type: SearchingErrorType,
    ) : SearchingUiState

    companion object {
        const val TOTAL_STEPS = 6
    }
}
