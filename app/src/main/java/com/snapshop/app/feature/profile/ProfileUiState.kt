package com.snapshop.app.feature.profile

import com.snapshop.app.core.model.User
import com.snapshop.app.core.model.UserQuota

data class ProfileUiState(
    val user: User? = null,
    val quota: UserQuota? = null,
    val isSubscribed: Boolean = true,
    val subscriptionStatus: String = "✦ Subscribed – Unlimited",
    val planName: String = "Yearly Plan",
    val renewsDate: String = "Renews Apr 19, 2027",
    val planPrice: String = "$39.99 / year",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
