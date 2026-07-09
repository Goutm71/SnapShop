package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

data class ApiResponseDto<T>(
    @SerializedName("statusCode") val statusCode: Int,
    @JsonAdapter(FlexibleApiMessageDeserializer::class)
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T? = null,
)

fun <T> ApiResponseDto<T>.ensureSuccess() {
    com.snapshop.app.core.network.ApiResponseStatus.validateOrThrow(statusCode, message)
}
