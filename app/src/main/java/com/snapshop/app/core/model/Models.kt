package com.snapshop.app.core.model

import androidx.compose.runtime.Immutable

@Immutable
data class User(
    val id: String,
    val name: String,
    val firstName: String = "",
    val lastName: String = "",
    val email: String,
    val mobileNumber: String = "",
    val avatarUrl: String? = null,
    val notificationsEnabled: Boolean = false,
    val isVerified: Boolean = true,
    val snapsUsed: Int = 0,
    val snapsTotal: Int = 10,
    val subscriptionType: String = "free",
    val planName: String = "Free",
    val billingCycle: String? = null,
    val isSubscribed: Boolean = false,
) {
    val quota: UserQuota get() = UserQuota(used = snapsUsed, total = snapsTotal)
}

@Immutable
data class RegistrationResult(
    val email: String,
    val mobileNumber: String,
    val message: String,
)

@Immutable
data class OtpSession(
    val email: String,
    val sessionId: String,
)

@Immutable
data class ResetSession(
    val email: String,
    val mobileNumber: String = "",
    val message: String,
    val sessionId: String = "",
)

@Immutable
data class VerifiedResetSession(
    val id: String,
    val email: String,
    val firstName: String = "",
    val lastName: String = "",
    val mobileNumber: String = "",
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val imageThumbUrl: String? = null,
    val resetToken: String? = null,
)

@Immutable
data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String,
    val brand: String = "",
    val rating: Float = 0f,
    val matchScore: Float? = null,
)

@Immutable
data class Snap(
    val id: String,
    val imageUrl: String,
    val title: String,
    val price: String,
    val brand: String,
    val description: String = "",
    val productUrl: String = "",
    val searchMode: String = "",
    val searchedAt: String = "",
)

@Immutable
data class SubscriptionPlan(
    val id: String,
    val name: String,
    val price: Double,
    val billingPeriod: String,
    val features: List<String>,
    val isPopular: Boolean = false,
)
