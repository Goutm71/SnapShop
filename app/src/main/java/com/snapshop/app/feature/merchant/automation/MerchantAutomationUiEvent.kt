package com.snapshop.app.feature.merchant.automation

sealed interface MerchantAutomationUiEvent {
    data object NavigateBack : MerchantAutomationUiEvent
}
