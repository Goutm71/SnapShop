package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiErrorResponseDto(
    @SerializedName("statusCode") val statusCode: Int? = null,
    @SerializedName("message") val message: String? = null,
)
