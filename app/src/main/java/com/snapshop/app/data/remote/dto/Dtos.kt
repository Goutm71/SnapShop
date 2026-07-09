package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AuthRequestDto(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("device_type") val deviceType: String,
    @SerializedName("device_token") val deviceToken: String,
)

data class ForgotPasswordRequestDto(
    @SerializedName("username") val username: String,
)

data class VerifyOtpDataDto(
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("id") val id: String? = null,
    @SerializedName("role_id") val roleId: Int? = null,
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("mobile_number") val mobileNumber: String? = null,
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("image_thumb_url") val imageThumbUrl: String? = null,
    @SerializedName("reset_token") val resetToken: String? = null,
)

data class ResetPasswordRequestDto(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("confirmPassword") val confirmPassword: String,
)

data class ResendOtpRequestDto(
    @SerializedName("username") val username: String,
)

data class RegisterRequestDto(
    @SerializedName("name") val fullName: String,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
)

data class RegisterResponseDto(
    @SerializedName("email") val email: String,
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("is_verified") val isVerified: Boolean = false,
    @SerializedName("expires_at") val expiresAt: Long,
)

data class SignInDataDto(
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("id") val id: String? = null,
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null,
)

data class AuthResponseDto(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserDto,
)

data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    @SerializedName("mobile_number") val mobileNumber: String? = null,
)

data class ProductDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("price") val price: Double,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("category") val category: String,
    @SerializedName("brand") val brand: String = "",
    @SerializedName("rating") val rating: Float = 0f,
    @SerializedName("match_score") val matchScore: Float? = null,
)

data class SnapDto(
    @SerializedName("id") val id: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("caption") val title: String,
    @SerializedName("price") val price: String ,
    @SerializedName("brand") val brand: String ,
    @SerializedName("created_at") val createdAt: Long,

)

data class SubscriptionPlanDto(
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("plan_name") val planName: String? = null,
    @SerializedName("plan_label") val planLabel: String? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("amount") val amount: Double? = null,
    @SerializedName("billing_period") val billingPeriod: String? = null,
    @SerializedName("billing_cycle") val billingCycle: String? = null,
    @SerializedName("features") val features: List<String>? = null,
    @SerializedName("benefits") val benefits: List<String>? = null,
    @SerializedName("is_popular") val isPopular: Boolean = false,
) {
    fun resolveId(): String =
        id?.takeIf { it.isNotBlank() }
            ?: mongoId?.takeIf { it.isNotBlank() }
            ?: "plan_${resolveBillingPeriod().ifBlank { "default" }}"

    fun resolveName(): String =
        name?.takeIf { it.isNotBlank() }
            ?: planName?.takeIf { it.isNotBlank() }
            ?: planLabel.orEmpty()

    fun resolvePrice(): Double = price ?: amount ?: 0.0

    fun resolveBillingPeriod(): String =
        billingPeriod?.takeIf { it.isNotBlank() } ?: billingCycle.orEmpty()

    fun resolveFeatures(): List<String> =
        features.orEmpty().ifEmpty { benefits.orEmpty() }

    fun resolveIsPopular(): Boolean =
        isPopular ||
            resolveName().contains("best value", ignoreCase = true) ||
            resolveBillingPeriod().equals("yearly", ignoreCase = true)
}

data class ProductsResponseDto(
    @SerializedName("products") val products: List<ProductDto>,
)

data class SnapsResponseDto(
    @SerializedName("snaps") val snaps: List<SnapDto>,
)

data class HistoryResponseDto(
    @SerializedName("history") val history: List<SnapDto>,
)

data class SubscriptionPlansResponseDto(
    @SerializedName("plans") val plans: List<SubscriptionPlanDto>,
)
