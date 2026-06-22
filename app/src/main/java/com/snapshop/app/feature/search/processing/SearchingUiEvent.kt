package com.snapshop.app.feature.search.processing

sealed interface SearchingUiEvent {
    data class NavigateToSearchResult(val resultId: String) : SearchingUiEvent
    data class NavigateToMerchantAutomation(
        val merchantUrl: String,
        val merchantName: String,
        val resultId: String,
    ) : SearchingUiEvent
    data object NavigateToNoMatch : SearchingUiEvent
    data object NavigateToHome : SearchingUiEvent
}
