package com.snapshop.app.feature.subscription

sealed interface SubscriptionUiAction {
    data class SelectPlan(val planId: String) : SubscriptionUiAction
    data object SubscribeClicked : SubscriptionUiAction
    data object SwitchPlanClicked : SubscriptionUiAction
    data object CancelPlanClicked : SubscriptionUiAction
    data object BackClicked : SubscriptionUiAction
    data object MaybeLaterClicked : SubscriptionUiAction
    data object Refresh : SubscriptionUiAction
}
