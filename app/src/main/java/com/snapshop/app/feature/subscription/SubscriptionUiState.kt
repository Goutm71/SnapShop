package com.snapshop.app.feature.subscription

import com.snapshop.app.core.model.SubscriptionPlan

data class SubscriptionUiState(
    val plans: List<SubscriptionPlan> = emptyList(),
    val selectedPlanId: String? = null,
    val isSubscribing: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
