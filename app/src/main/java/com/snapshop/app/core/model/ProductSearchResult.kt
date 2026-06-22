package com.snapshop.app.core.model

data class BuyingOption(
    val position: Int,
    val name: String,
    val buyUrl: String,
    val title: String,
    val price: String,
    val extractedPrice: Double? = null,
    val total: String,
    val logo: String?,
    val rating: Double?,
    val reviews: Int?,
    val availability: String?,
    val distanceLabel: String?,
)

data class ProductSearchResult(
    val resultId: String,
    val vendor: String,
    val scope: SearchScope,
    val title: String,
    val description: String,
    val imageUrl: String,
    val price: String,
    val vendorUrl: String,
    val brand: String = "",
    val category: String = "",
    val rating: Double? = null,
    val reviews: Int? = null,
    val priceRange: String = "",
    val location: String = "",
    val buyingOptions: List<BuyingOption> = emptyList(),
    val searchQuota: SearchQuota? = null,
)
