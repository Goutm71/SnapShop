package com.snapshop.app.data.repository.remote

import android.content.Context
import android.net.Uri
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.location.LocationProvider
import com.snapshop.app.core.model.ProductSearchResult
import com.snapshop.app.core.model.SearchQuota
import com.snapshop.app.core.model.SearchScope
import com.snapshop.app.core.model.VisualSearchResult
import com.snapshop.app.core.network.MultipartRequestBuilder
import com.snapshop.app.data.mapper.toApiMode
import com.snapshop.app.data.mapper.toVisualSearchResult
import com.snapshop.app.data.remote.api.SearchApi
import com.snapshop.app.data.repository.BaseRepository
import com.snapshop.app.feature.search.processing.ItemSearchRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteItemSearchRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val searchApi: SearchApi,
    private val locationProvider: LocationProvider,
) : BaseRepository(), ItemSearchRepository {

    private val resultCache = ConcurrentHashMap<String, ProductSearchResult>()
    private val cachedSearchQuota = AtomicReference<SearchQuota?>(null)

    override fun getCachedSearchQuota(): SearchQuota? = cachedSearchQuota.get()

    override suspend fun searchItem(
        imageUri: Uri,
        scope: SearchScope,
    ): ApiResult<VisualSearchResult> = safeApiCall {
        val fallbackResultId = "search_${System.currentTimeMillis()}"
        val searchLocation = locationProvider.getSearchLocation()
        val response = searchApi.productSearch(
            image = MultipartRequestBuilder.imagePart(context, imageUri),
            mode = MultipartRequestBuilder.textPart(scope.toApiMode()),
            latitude = MultipartRequestBuilder.textPart(searchLocation.latitude),
            longitude = MultipartRequestBuilder.textPart(searchLocation.longitude),
            location = MultipartRequestBuilder.textPart(searchLocation.locationLabel),
        )

        val (visualResult, productResult) = response.toVisualSearchResult(
            scope = scope,
            fallbackResultId = fallbackResultId,
        )

        productResult?.let { result ->
            resultCache[result.resultId] = result
            result.searchQuota?.let { cachedSearchQuota.set(it) }
        }
        visualResult
    }

    override suspend fun getSearchResult(resultId: String): ApiResult<ProductSearchResult> =
        safeApiCall {
            resultCache[resultId]
                ?: throw IllegalStateException("Search result not found. Please search again.")
        }
}
