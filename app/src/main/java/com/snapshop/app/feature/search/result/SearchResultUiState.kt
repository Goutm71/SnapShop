package com.snapshop.app.feature.search.result

import com.snapshop.app.core.model.ProductSearchResult

sealed interface SearchResultUiState {
    data object Loading : SearchResultUiState

    data class Success(
        val result: ProductSearchResult,
        val isDescriptionExpanded: Boolean = false,
        val showOrderConfirmation: Boolean = false,
    ) : SearchResultUiState

    data class Error(
        val message: String,
    ) : SearchResultUiState
}
