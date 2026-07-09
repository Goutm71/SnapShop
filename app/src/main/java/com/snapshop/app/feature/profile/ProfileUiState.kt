package com.snapshop.app.feature.profile

import com.snapshop.app.core.model.User
import com.snapshop.app.core.model.UserQuota

data class ProfileUiState(
    val user: User? = null,
    val quota: UserQuota? = null,
    val isSubscribed: Boolean = false,
    val subscriptionStatus: String = "✦ Free Plan",
    val planName: String = "Free Plan",
    val renewsDate: String = "",
    val planPrice: String? = null,
    val planActionLabel: String = "Subscribe",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

fun User.toProfileUiState(isLoading: Boolean = false, errorMessage: String? = null): ProfileUiState {
    val subscribed = isSubscribed
    val resolvedPlanName = when {
        subscribed -> planName.takeIf { it.isNotBlank() && !it.equals("free", ignoreCase = true) }
            ?: "Yearly Plan"
        else -> "Free Plan"
    }

    return ProfileUiState(
        user = this,
        quota = if (subscribed) null else quota,
        isSubscribed = subscribed,
        subscriptionStatus = if (subscribed) {
            "✦ Subscribed – Unlimited"
        } else {
            "✦ Free Plan"
        },
        planName = resolvedPlanName,
        renewsDate = if (subscribed) {
            "Renews Apr 19, 2027"
        } else {
            "Renews Apr 19, 2026"
        },
        planPrice = if (subscribed) {
            billingCycle?.takeIf { it.contains("$") } ?: "$39.99 / year"
        } else {
            null
        },
        planActionLabel = if (subscribed) "Manage" else "Subscribe",
        isLoading = isLoading,
        errorMessage = errorMessage,
    )
}
