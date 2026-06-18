package com.snapshop.app.data.repository.remote

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.Product
import com.snapshop.app.data.mapper.toDomainProducts
import com.snapshop.app.data.remote.api.SearchApi
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.data.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteSearchRepository @Inject constructor(
    private val searchApi: SearchApi,
) : BaseRepository(), SearchRepository {

    override fun searchProducts(query: String): Flow<ApiResult<List<Product>>> {
        if (query.isBlank()) {
            return flow { emit(ApiResult.Success(emptyList())) }
        }

        return safeFlowApiCall {
            searchApi.searchProducts(query)
        }.map { result ->
            when (result) {
                is ApiResult.Success -> ApiResult.Success(result.data.products.toDomainProducts())
                is ApiResult.Error -> result
                is ApiResult.Loading -> ApiResult.Loading
            }
        }
    }
}
