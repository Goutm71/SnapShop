package com.snapshop.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProductSearchDataDto(
    @SerializedName("detectedProduct") val detectedProduct: DetectedProductDto? = null,
    @SerializedName("searchQuery") val searchQuery: String? = null,
    @SerializedName("mode") val mode: String? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("userLocation") val userLocation: UserLocationDto? = null,
    @SerializedName("product") val product: SearchProductDto? = null,
    @SerializedName("buyingOptions") val buyingOptions: List<BuyingOptionDto>? = null,
    @SerializedName("destination") val destination: SearchDestinationDto? = null,
    @SerializedName("searchHistory") val searchHistory: SearchHistoryDto? = null,
    @SerializedName("remainingSearches") val remainingSearches: Int? = null,
    @SerializedName("freeSearchLimit") val freeSearchLimit: Int? = null,
    @SerializedName("totalSearchCount") val totalSearchCount: Int? = null,
)

data class DetectedProductDto(
    @SerializedName("productName") val productName: String? = null,
    @SerializedName("brand") val brand: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("color") val color: String? = null,
)

data class UserLocationDto(
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
)

data class SearchProductDto(
    @SerializedName("title") val title: String? = null,
    @SerializedName("brand") val brand: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("rating") val rating: Double? = null,
    @SerializedName("reviews") val reviews: Int? = null,
    @SerializedName("priceRange") val priceRange: String? = null,
)

data class BuyingOptionDto(
    @SerializedName("position") val position: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("buyUrl") val buyUrl: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("price") val price: String? = null,
    @SerializedName("extractedPrice") val extractedPrice: Double? = null,
    @SerializedName("originalPrice") val originalPrice: String? = null,
    @SerializedName("shipping") val shipping: String? = null,
    @SerializedName("total") val total: String? = null,
    @SerializedName("logo") val logo: String? = null,
    @SerializedName("rating") val rating: Double? = null,
    @SerializedName("reviews") val reviews: Int? = null,
    @SerializedName("detailsAndOffers") val detailsAndOffers: List<String>? = null,
    @SerializedName("availability") val availability: String? = null,
    @SerializedName("distance") val distance: SearchDistanceDto? = null,
)

data class SearchDistanceDto(
    @SerializedName("value") val value: Int? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("label") val label: String? = null,
)

data class SearchDestinationDto(
    @SerializedName("store") val store: String? = null,
    @SerializedName("buyUrl") val buyUrl: String? = null,
    @SerializedName("price") val price: String? = null,
    @SerializedName("availability") val availability: String? = null,
    @SerializedName("distance") val distance: SearchDistanceDto? = null,
)

data class SearchHistoryDto(
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("productKey") val productKey: String? = null,
    @SerializedName("imageName") val imageName: String? = null,
    @SerializedName("productImageUrl") val productImageUrl: String? = null,
    @SerializedName("detailsPageUrl") val detailsPageUrl: String? = null,
    @SerializedName("sourceSite") val sourceSite: String? = null,
    @SerializedName("mode") val mode: String? = null,
)
