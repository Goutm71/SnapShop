package com.snapshop.app.data.remote.dto

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type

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
    @SerializedName("price") val price: String? = null,
    @SerializedName("searchedAt") val searchedAt: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
)

data class ProductSearchHistoryDataDto(
    @SerializedName("history") val history: List<SearchHistoryDto>? = null,
    @SerializedName("searchHistory") val searchHistory: List<SearchHistoryDto>? = null,
    @SerializedName("items") val items: List<SearchHistoryDto>? = null,
) {
    fun resolveItems(): List<SearchHistoryDto> {
        return history.orEmpty()
            .ifEmpty { searchHistory.orEmpty() }
            .ifEmpty { items.orEmpty() }
    }
}

@JsonAdapter(SearchHistoryApiResponseDeserializer::class)
data class SearchHistoryApiResponse(
    @SerializedName("statusCode") val statusCode: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: ProductSearchHistoryDataDto? = null,
)

class SearchHistoryApiResponseDeserializer : JsonDeserializer<SearchHistoryApiResponse> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext,
    ): SearchHistoryApiResponse {
        val root = json.asJsonObject
        val statusCode = root.get("statusCode")?.asInt ?: 0
        val message = FlexibleApiMessageDeserializer.parseApiMessage(root.get("message"))
        val dataElement = root.get("data")

        val data = when {
            dataElement == null || dataElement.isJsonNull -> null
            dataElement.isJsonArray -> {
                val listType = object : TypeToken<List<SearchHistoryDto>>() {}.type
                val items = context.deserialize<List<SearchHistoryDto>>(dataElement, listType)
                ProductSearchHistoryDataDto(history = items)
            }
            dataElement.isJsonObject -> {
                context.deserialize(dataElement, ProductSearchHistoryDataDto::class.java)
            }
            else -> null
        }

        return SearchHistoryApiResponse(
            statusCode = statusCode,
            message = message,
            data = data,
        )
    }
}
