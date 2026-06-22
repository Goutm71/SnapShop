package com.snapshop.app.feature.profile

import com.snapshop.app.core.model.User
import com.snapshop.app.core.model.UserQuota

data class ProfileUiState(
    val user: User? = null,
    val quota: UserQuota? = null,
    val isSubscribed: Boolean = false,
    val subscriptionStatus: String = "Free Plan",
    val planName: String = "Free",
    val renewsDate: String = "N/A",
    val planPrice: String = "$0 / month",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

fun User.toProfileUiState(isLoading: Boolean = false, errorMessage: String? = null): ProfileUiState {
    val subscribed = isSubscribed
    return ProfileUiState(
        user = this,
        quota = quota,
        isSubscribed = subscribed,
        subscriptionStatus = if (subscribed) "✦ Subscribed – Unlimited" else planName,
        planName = planName,
        renewsDate = billingCycle?.takeIf { it.isNotBlank() } ?: "N/A",
        planPrice = when {
            subscribed && !billingCycle.isNullOrBlank() -> billingCycle
            subscribed -> "Subscribed"
            else -> "$0 / month"
        },
        isLoading = isLoading,
        errorMessage = errorMessage,
    )
}
