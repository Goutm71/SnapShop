package com.snapshop.app.data.mock

import android.net.Uri
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.BuyingOption
import com.snapshop.app.core.model.ProductSearchResult
import com.snapshop.app.core.model.SearchQuota
import com.snapshop.app.core.model.SearchScope
import com.snapshop.app.core.model.VisualSearchResult
import com.snapshop.app.feature.search.processing.ItemSearchRepository
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class MockItemSearchRepository @Inject constructor() : ItemSearchRepository {

    private val resultCache = ConcurrentHashMap<String, ProductSearchResult>()
    private val cachedSearchQuota = AtomicReference(
        SearchQuota(used = 0, total = 10, remaining = 10),
    )

    override fun getCachedSearchQuota(): SearchQuota? = cachedSearchQuota.get()

    override suspend fun searchItem(
        imageUri: Uri,
        scope: SearchScope,
    ): ApiResult<VisualSearchResult> {
        return try {
            delay(SEARCH_DELAY_MS)
            val isMatch = Random.nextFloat() < SUCCESS_PROBABILITY
            if (isMatch) {
                val resultId = "search_${System.currentTimeMillis()}"
                val quota = SearchQuota(
                    used = cachedSearchQuota.get()?.used?.plus(1) ?: 1,
                    total = cachedSearchQuota.get()?.total ?: 10,
                    remaining = (cachedSearchQuota.get()?.remaining ?: 10) - 1,
                ).let {
                    SearchQuota(
                        used = it.used.coerceAtMost(it.total),
                        total = it.total,
                        remaining = it.remaining.coerceAtLeast(0),
                    )
                }
                cachedSearchQuota.set(quota)

                val result = createMockResult(
                    resultId = resultId,
                    scope = scope,
                    searchQuota = quota,
                )
                resultCache[resultId] = result
                ApiResult.Success(
                    VisualSearchResult.Match(
                        resultId = resultId,
                        searchQuota = quota,
                    ),
                )
            } else {
                ApiResult.Success(VisualSearchResult.NoMatch)
            }
        } catch (exception: Exception) {
            ApiResult.Error(
                message = exception.message ?: "Search failed. Please try again.",
                cause = exception,
            )
        }
    }

    override suspend fun getSearchResult(resultId: String): ApiResult<ProductSearchResult> {
        return try {
            delay(RESULT_DELAY_MS)
            val cached = resultCache[resultId]
            if (cached != null) {
                ApiResult.Success(cached)
            } else {
                ApiResult.Success(
                    createMockResult(
                        resultId = resultId,
                        scope = SearchScope.WORLDWIDE,
                        searchQuota = cachedSearchQuota.get(),
                    ),
                )
            }
        } catch (exception: Exception) {
            ApiResult.Error(
                message = exception.message ?: "Unable to load search result.",
                cause = exception,
            )
        }
    }

    private fun createMockResult(
        resultId: String,
        scope: SearchScope,
        searchQuota: SearchQuota?,
    ): ProductSearchResult {
        val vendor = if (scope == SearchScope.WORLDWIDE) "Amazon" else "Vijay Sales"
        return ProductSearchResult(
            resultId = resultId,
            vendor = vendor,
            scope = scope,
            title = "Apple 35W Dual USB-C Power Adapter",
            description = "Apple USB-C Power Adapter. Brand: Apple. Category: Power Adapters. Color: White",
            imageUrl = MOCK_IMAGE_KEY,
            price = if (scope == SearchScope.WORLDWIDE) "₹4,899" else "₹4,900",
            vendorUrl = if (scope == SearchScope.WORLDWIDE) {
                "https://www.amazon.in"
            } else {
                "https://www.vijaysales.com"
            },
            brand = "Apple",
            category = "Power Adapters",
            rating = 4.7,
            reviews = 1807,
            priceRange = "₹4,899-₹5,800",
            location = "New Delhi, India",
            buyingOptions = listOf(
                BuyingOption(
                    position = 1,
                    name = vendor,
                    buyUrl = if (scope == SearchScope.WORLDWIDE) "https://www.amazon.in" else "https://www.vijaysales.com",
                    title = "Apple 35W Dual USB-C Power Adapter",
                    price = if (scope == SearchScope.WORLDWIDE) "₹4,899" else "₹4,900",
                    total = if (scope == SearchScope.WORLDWIDE) "₹4,899" else "₹4,900",
                    logo = null,
                    rating = 4.7,
                    reviews = 1807,
                    availability = "store",
                    distanceLabel = if (scope == SearchScope.LOCAL) "19 km away" else null,
                ),
            ),
            searchQuota = searchQuota,
        )
    }

    private companion object {
        const val SEARCH_DELAY_MS = 6_000L
        const val RESULT_DELAY_MS = 800L
        const val SUCCESS_PROBABILITY = 0.8f
        const val MOCK_IMAGE_KEY = "search_result_product_sample"
    }
}
