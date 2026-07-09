package com.snapshop.app.data.repository

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.common.HttpErrorParser
import com.snapshop.app.core.network.UnauthorizedSessionHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

abstract class BaseRepository {

    protected suspend fun simulateNetworkLatency() {
        delay(AppConstants.MOCK_NETWORK_DELAY_MS)
    }

    protected suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> =
        try {
            ApiResult.Success(block())
        } catch (e: Exception) {
            val message = HttpErrorParser.messageFrom(e, DEFAULT_ERROR_MESSAGE)
            UnauthorizedSessionHandler.handleIfNeeded(e)
            ApiResult.Error(
                message = message,
                cause = e,
            )
        }

    protected fun <T> safeFlowApiCall(block: suspend () -> T): Flow<ApiResult<T>> = flow {
        emit(ApiResult.Loading)
        emit(safeApiCall(block))
    }

    protected companion object {
        const val DEFAULT_ERROR_MESSAGE = "Something went wrong. Please try again."
    }
}
