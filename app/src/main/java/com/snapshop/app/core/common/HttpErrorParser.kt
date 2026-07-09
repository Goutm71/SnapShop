package com.snapshop.app.core.common

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.snapshop.app.core.network.ApiException
import com.snapshop.app.data.remote.dto.ApiErrorResponseDto
import com.snapshop.app.data.remote.dto.FlexibleApiMessageDeserializer
import retrofit2.HttpException

object HttpErrorParser {
    private val gson = Gson()

    fun isUnauthorizedStatus(statusCode: Int): Boolean =
        statusCode == 401 || statusCode == 403

    fun isUnauthorized(throwable: Throwable): Boolean =
        throwable is HttpException && isUnauthorizedStatus(throwable.code())

    fun messageFrom(throwable: Throwable, fallback: String): String {
        if (throwable is ApiException) {
            return throwable.message?.takeIf { it.isNotBlank() } ?: fallback
        }

        if (throwable is HttpException) {
            messageFromHttpException(throwable)?.let { return it }
        }

        throwable.message
            ?.takeIf { it.isNotBlank() && !isGenericHttpMessage(it) }
            ?.let { return it }

        return fallback
    }

    fun messageFromErrorBody(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null

        runCatching {
            gson.fromJson(errorBody, ApiErrorResponseDto::class.java).message
        }.getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        return messageFromErrorBodyFallback(errorBody)
    }

    private fun messageFromHttpException(exception: HttpException): String? {
        val errorBody = exception.response()?.errorBody()?.string()
        return messageFromErrorBody(errorBody)
    }

    private fun messageFromErrorBodyFallback(errorBody: String): String? =
        runCatching {
            val root = JsonParser.parseString(errorBody)
            if (!root.isJsonObject) return@runCatching null
            FlexibleApiMessageDeserializer.parseApiMessage(root.asJsonObject.get("message"))
                .takeIf { it.isNotBlank() }
        }.getOrNull()

    private fun isGenericHttpMessage(message: String): Boolean =
        message.startsWith("HTTP ") && message.contains("http", ignoreCase = true)
}
