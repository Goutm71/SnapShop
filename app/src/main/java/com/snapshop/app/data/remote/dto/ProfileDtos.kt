package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CustomerProfileDto(
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("mobile_number") val mobileNumber: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("image_thumb_url") val imageThumbUrl: String? = null,
    @SerializedName("used") val used: Int? = null,
    @SerializedName("total") val total: Int? = null,
)

data class UpdateProfileRequestDto(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("mobile_number") val mobileNumber: String,
)
