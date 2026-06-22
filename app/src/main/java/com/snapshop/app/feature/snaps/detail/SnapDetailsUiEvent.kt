package com.snapshop.app.feature.snaps.detail

sealed interface SnapDetailsUiEvent {
    data object NavigateBack : SnapDetailsUiEvent
    data class NavigateToMerchantAutomation(
        val merchantUrl: String,
        val merchantName: String,
        val resultId: String,
    ) : SnapDetailsUiEvent

    data object ShowVendorUnavailable : SnapDetailsUiEvent
}
