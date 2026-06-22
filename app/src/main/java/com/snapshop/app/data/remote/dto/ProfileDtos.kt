package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CustomerDetailsDto(
    @SerializedName("user") val user: CustomerUserDto? = null,
    @SerializedName("subscription") val subscription: CustomerSubscriptionDto? = null,
)

data class CustomerUserDto(
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("mobile_number") val mobileNumber: String? = null,
    @SerializedName("notification") val notification: Boolean? = null,
    @SerializedName("image_thumb_url") val imageThumbUrl: String? = null,
)

data class CustomerSubscriptionDto(
    @SerializedName("type") val type: String? = null,
    @SerializedName("plan_name") val planName: String? = null,
    @SerializedName("billing_cycle") val billingCycle: String? = null,
    @SerializedName("total_search_count") val totalSearchCount: Int? = null,
)

data class UpdateProfileRequestDto(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("mobile_number") val mobileNumber: String,
)
