package com.snapshop.app.feature.subscription

sealed interface SubscriptionUiEvent {
    data object NavigateBack : SubscriptionUiEvent
    data object NavigateToSuccess : SubscriptionUiEvent
    data class ShowError(val message: String) : SubscriptionUiEvent
}
