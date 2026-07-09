package com.snapshop.app.data.mapper

import com.snapshop.app.core.network.ApiResponseStatus
import com.snapshop.app.core.network.ApiException
import com.snapshop.app.core.model.BuyingOption
import com.snapshop.app.core.model.ProductSearchResult
import com.snapshop.app.core.model.SearchQuota
import com.snapshop.app.core.model.SearchScope
import com.snapshop.app.core.model.Snap
import com.snapshop.app.core.model.VisualSearchResult
import com.snapshop.app.data.remote.dto.ApiResponseDto
import com.snapshop.app.data.remote.dto.BuyingOptionDto
import com.snapshop.app.data.remote.dto.ProductSearchDataDto
import com.snapshop.app.data.remote.dto.SearchHistoryApiResponse
import com.snapshop.app.data.remote.dto.SearchHistoryDto

fun ApiResponseDto<ProductSearchDataDto>.toVisualSearchResult(
    scope: SearchScope,
    fallbackResultId: String,
): Pair<VisualSearchResult, ProductSearchResult?> {
    ApiResponseStatus.validateOrThrow(statusCode, message)

    val data = data ?: throw ApiException(message, statusCode)
    val domainResult = data.toProductSearchResult(
        scope = scope,
        fallbackResultId = fallbackResultId,
    ) ?: return VisualSearchResult.NoMatch to null

    return VisualSearchResult.Match(
        resultId = domainResult.resultId,
        searchQuota = domainResult.searchQuota,
    ) to domainResult
}

fun ProductSearchDataDto.toSearchQuota(): SearchQuota? {
    val total = freeSearchLimit ?: return null
    val used = totalSearchCount ?: (total - (remainingSearches ?: total))
    val remaining = remainingSearches ?: (total - used).coerceAtLeast(0)
    return SearchQuota(
        used = used,
        total = total,
        remaining = remaining,
    )
}

private fun ProductSearchDataDto.toProductSearchResult(
    scope: SearchScope,
    fallbackResultId: String,
): ProductSearchResult? {
    val resolvedTitle = product?.title
        ?: detectedProduct?.productName
        ?: searchHistory?.imageName
    if (resolvedTitle.isNullOrBlank()) return null

    val destinationStore = destination?.store.orEmpty()
    val historyStore = searchHistory?.sourceSite.orEmpty()
    val vendor = destinationStore.ifBlank { historyStore }.ifBlank {
        buyingOptions?.firstOrNull()?.name.orEmpty()
    }

    val vendorUrl = destination?.buyUrl
        ?: searchHistory?.detailsPageUrl
        ?: buyingOptions?.firstOrNull()?.buyUrl
        .orEmpty()

    val price = destination?.price
        ?: product?.priceRange
        ?: buyingOptions?.firstOrNull()?.price
        .orEmpty()

    val imageUrl = product?.thumbnail
        ?: searchHistory?.productImageUrl
        .orEmpty()

    return ProductSearchResult(
        resultId = searchHistory?.resolveId()?.takeIf { it.isNotBlank() } ?: fallbackResultId,
        vendor = vendor,
        scope = scope,
        title = resolvedTitle,
        description = buildDescription(),
        imageUrl = imageUrl,
        price = price,
        vendorUrl = vendorUrl,
        brand = product?.brand ?: detectedProduct?.brand.orEmpty(),
        category = detectedProduct?.category.orEmpty(),
        rating = product?.rating,
        reviews = product?.reviews,
        priceRange = product?.priceRange.orEmpty(),
        location = location.orEmpty(),
        buyingOptions = buyingOptions.orEmpty().map { it.toDomain() },
        searchQuota = toSearchQuota(),
    )
}

private fun ProductSearchDataDto.buildDescription(): String {
    val detected = detectedProduct ?: return searchQuery.orEmpty()
    return buildList {
        detected.productName?.takeIf { it.isNotBlank() }?.let { add(it) }
        detected.brand?.takeIf { it.isNotBlank() }?.let { add("Brand: $it") }
        detected.category?.takeIf { it.isNotBlank() }?.let { add("Category: $it") }
        detected.color?.takeIf { it.isNotBlank() }?.let { add("Color: $it") }
    }.joinToString(". ")
}

private fun SearchHistoryDto.resolveId(): String =
    id?.takeIf { it.isNotBlank() } ?: mongoId.orEmpty()

fun SearchHistoryDto.toSnap(): Snap = Snap(
    id = resolveId(),
    imageUrl = productImageUrl.orEmpty(),
    title = imageName?.takeIf { it.isNotBlank() } ?: productKey.orEmpty(),
    price = price.orEmpty(),
    brand = sourceSite.orEmpty(),
    description = buildSnapDescription(),
    productUrl = detailsPageUrl.orEmpty(),
    searchMode = mode.orEmpty(),
    searchedAt = searchedAt.orEmpty(),
)

private fun SearchHistoryDto.buildSnapDescription(): String {
    return buildList {
        productKey?.takeIf { it.isNotBlank() }?.let { add(it) }
        searchedAt?.takeIf { it.isNotBlank() }?.let { add("Searched: ${formatSearchedAt(it)}") }
    }.joinToString(". ")
}

private fun formatSearchedAt(raw: String): String {
    return raw.substringBefore("T").ifBlank { raw }
}

fun SearchHistoryApiResponse.toSearchHistorySnaps(): List<Snap> {
    ApiResponseStatus.validateOrThrow(statusCode, message)
    return data?.resolveItems().orEmpty().map { it.toSnap() }
}

private fun BuyingOptionDto.toDomain(): BuyingOption = BuyingOption(
    position = position ?: 0,
    name = name.orEmpty(),
    buyUrl = buyUrl.orEmpty(),
    title = title.orEmpty(),
    price = price.orEmpty(),
    extractedPrice = extractedPrice,
    total = total.orEmpty(),
    logo = logo,
    rating = rating,
    reviews = reviews,
    availability = availability,
    distanceLabel = distance?.label,
)

fun SearchScope.toApiMode(): String = when (this) {
    SearchScope.LOCAL -> "local"
    SearchScope.WORLDWIDE -> "worldwide"
}
