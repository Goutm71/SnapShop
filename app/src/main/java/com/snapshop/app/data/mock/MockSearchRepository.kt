package com.snapshop.app.data.mock

import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.Product
import com.snapshop.app.data.mapper.toDomainProducts
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.data.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockSearchRepository @Inject constructor(
    private val mockApi: MockApiService,
) : BaseRepository(), SearchRepository {

    override fun searchProducts(query: String): Flow<ApiResult<List<Product>>> {
        if (query.isBlank()) {
            return flow { emit(ApiResult.Success(emptyList())) }
        }

        return safeFlowApiCall {
            simulateNetworkLatency()
            mockApi.searchProducts(query)
        }.map { result ->
            when (result) {
                is ApiResult.Success -> ApiResult.Success(result.data.products.toDomainProducts())
                is ApiResult.Error -> result
                is ApiResult.Loading -> ApiResult.Loading
            }
        }
    }
}
