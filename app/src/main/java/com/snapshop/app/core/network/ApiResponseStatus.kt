package com.snapshop.app.core.network

object ApiResponseStatus {
    fun validateOrThrow(statusCode: Int, message: String?) {
        UnauthorizedSessionHandler.handleIfNeeded(statusCode)
        if (statusCode != 200) {
            throw ApiException(
                message = message?.takeIf { it.isNotBlank() } ?: "Request failed",
                statusCode = statusCode,
            )
        }
    }
}
