package com.snapshop.app.core.common

import com.google.gson.Gson
import com.snapshop.app.data.remote.dto.ApiErrorResponseDto
import retrofit2.HttpException

object HttpErrorParser {
    private val gson = Gson()

    fun messageFrom(throwable: Throwable, fallback: String): String {
        if (throwable is HttpException) {
            val errorBody = throwable.response()?.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                runCatching {
                    gson.fromJson(errorBody, ApiErrorResponseDto::class.java).message
                }.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }
            }
        }

        return throwable.message?.takeIf { it.isNotBlank() } ?: fallback
    }
}
