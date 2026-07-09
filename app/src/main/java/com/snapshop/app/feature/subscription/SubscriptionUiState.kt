package com.snapshop.app.feature.subscription

import com.snapshop.app.core.model.SubscriptionPlan

data class SubscriptionUiState(
    val plans: List<SubscriptionPlan> = emptyList(),
    val selectedPlanId: String? = null,
    val isSubscribed: Boolean = false,
    val currentPlanId: String? = null,
    val currentPlanName: String = "",
    val currentPlanRenewsOn: String = "",
    val currentPlanPrice: String = "",
    val isSubscribing: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
) {
    val canSwitchPlan: Boolean =
        isSubscribed && selectedPlanId != null && selectedPlanId != currentPlanId

    val selectedPlan: SubscriptionPlan?
        get() = plans.firstOrNull { it.id == selectedPlanId }
}
