package com.snapshop.app.feature.search.result

sealed interface SearchResultUiEvent {
    data object NavigateToHome : SearchResultUiEvent
    data object NavigateToCamera : SearchResultUiEvent
    data class OpenVendorUrl(val url: String) : SearchResultUiEvent
    data class NavigateToMerchantAutomation(
        val merchantUrl: String,
        val merchantName: String,
        val resultId: String,
    ) : SearchResultUiEvent
    data object ShowVendorUnavailable : SearchResultUiEvent
}
