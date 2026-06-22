package com.snapshop.app.data.repository.remote

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.Snap
import com.snapshop.app.data.mapper.toSearchHistorySnaps
import com.snapshop.app.data.remote.api.HistoryApi
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.data.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteHistoryRepository @Inject constructor(
    private val historyApi: HistoryApi,
) : BaseRepository(), HistoryRepository {

    override fun getHistory(): Flow<ApiResult<List<Snap>>> =
        safeFlowApiCall {
            historyApi.getSearchHistory().toSearchHistorySnaps()
        }.map { result ->
            when (result) {
                is ApiResult.Success -> ApiResult.Success(result.data)
                is ApiResult.Error -> result
                is ApiResult.Loading -> ApiResult.Loading
            }
        }

    override fun getSnap(id: String): Flow<ApiResult<Snap>> =
        getHistory().map { result ->
            when (result) {
                is ApiResult.Success -> {
                    val snap = result.data.find { it.id == id }
                    if (snap != null) {
                        ApiResult.Success(snap)
                    } else {
                        ApiResult.Error("Snap not found")
                    }
                }
                is ApiResult.Error -> result
                is ApiResult.Loading -> ApiResult.Loading
            }
        }
}
