package com.snapshop.app.feature.subscription.success

sealed interface SubscriptionSuccessUiEvent {
    data object NavigateToHome : SubscriptionSuccessUiEvent
}
