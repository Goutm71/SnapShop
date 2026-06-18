package com.snapshop.app.feature.search.result

sealed interface SearchResultUiEvent {
    data object NavigateToHome : SearchResultUiEvent
    data object NavigateToCamera : SearchResultUiEvent
    data class OpenVendorUrl(val url: String) : SearchResultUiEvent
    data object ShowVendorUnavailable : SearchResultUiEvent
}
