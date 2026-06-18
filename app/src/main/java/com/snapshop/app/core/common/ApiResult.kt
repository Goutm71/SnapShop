package com.snapshop.app.core.common

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val cause: Throwable? = null) : ApiResult<Nothing>()
    data object Loading : ApiResult<Nothing>()
}

val ApiResult<*>.isSuccess: Boolean
    get() = this is ApiResult.Success

val ApiResult<*>.isError: Boolean
    get() = this is ApiResult.Error

val ApiResult<*>.isLoading: Boolean
    get() = this is ApiResult.Loading

fun <T> ApiResult<T>.getOrNull(): T? = when (this) {
    is ApiResult.Success -> data
    else -> null
}

fun <T> ApiResult<T>.getErrorMessage(): String? = when (this) {
    is ApiResult.Error -> message
    else -> null
}

inline fun <T> ApiResult<T>.onSuccess(action: (T) -> Unit): ApiResult<T> {
    if (this is ApiResult.Success) action(data)
    return this
}

inline fun <T> ApiResult<T>.onError(action: (String) -> Unit): ApiResult<T> {
    if (this is ApiResult.Error) action(message)
    return this
}

inline fun <T> ApiResult<T>.onLoading(action: () -> Unit): ApiResult<T> {
    if (this is ApiResult.Loading) action()
    return this
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.Error -> ApiResult.Error(message, cause)
    is ApiResult.Loading -> ApiResult.Loading
}

suspend inline fun <T, R> ApiResult<T>.mapSuspend(crossinline transform: suspend (T) -> R): ApiResult<R> =
    when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> ApiResult.Error(message, cause)
        is ApiResult.Loading -> ApiResult.Loading
    }

inline fun <T, R> ApiResult<T>.fold(
    onSuccess: (T) -> R,
    onError: (String) -> R,
    onLoading: () -> R,
): R = when (this) {
    is ApiResult.Success -> onSuccess(data)
    is ApiResult.Error -> onError(message)
    is ApiResult.Loading -> onLoading()
}
