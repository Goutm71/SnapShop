package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

data class ApiErrorResponseDto(
    @SerializedName("statusCode") val statusCode: Int? = null,
    @JsonAdapter(FlexibleApiMessageDeserializer::class)
    @SerializedName("message") val message: String? = null,
)
