package com.snapshop.app.feature.subscription.success

sealed interface SubscriptionSuccessUiAction {
    data object StartShoppingClicked : SubscriptionSuccessUiAction
}
