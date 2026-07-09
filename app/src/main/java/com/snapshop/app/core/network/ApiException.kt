package com.snapshop.app.core.network

class ApiException(
    message: String,
    val statusCode: Int? = null,
) : Exception(message)
