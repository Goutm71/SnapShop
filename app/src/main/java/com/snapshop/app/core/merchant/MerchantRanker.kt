package com.snapshop.app.core.merchant

import androidx.core.net.toUri
import com.snapshop.app.core.model.BuyingOption
import com.snapshop.app.core.model.ProductSearchResult
import javax.inject.Inject
import javax.inject.Singleton

data class RankedBuyingOption(
    val option: BuyingOption,
    val price: Double,
)

@Singleton
class MerchantRanker @Inject constructor() {

    fun rank(options: List<BuyingOption>): List<RankedBuyingOption> {
        return options
            .map { option -> RankedBuyingOption(option = option, price = effectivePrice(option)) }
            .sortedBy { ranked -> ranked.price }
    }

    fun selectBest(options: List<BuyingOption>): BuyingOption? {
        if (options.isEmpty()) return null
        return rank(options).firstOrNull()?.option
    }

    fun selectBestForResult(result: ProductSearchResult): BuyingOption? {
        if (result.buyingOptions.isNotEmpty()) {
            return selectBest(result.buyingOptions)
        }
        if (!isValidUrl(result.vendorUrl)) return null
        return BuyingOption(
            position = 1,
            name = result.vendor,
            buyUrl = result.vendorUrl,
            title = result.title,
            price = result.price,
            extractedPrice = parsePrice(result.price).takeIf { it < Double.MAX_VALUE },
            total = result.price,
            logo = null,
            rating = result.rating,
            reviews = result.reviews,
            availability = null,
            distanceLabel = null,
        )
    }

    fun effectivePrice(option: BuyingOption): Double {
        return option.extractedPrice
            ?: parsePrice(option.price).takeIf { it < Double.MAX_VALUE }
            ?: parsePrice(option.total).takeIf { it < Double.MAX_VALUE }
            ?: Double.MAX_VALUE
    }

    private fun parsePrice(price: String): Double {
        val numeric = price.replace(Regex("[^0-9.]"), "")
        return numeric.toDoubleOrNull() ?: Double.MAX_VALUE
    }

    private fun isValidUrl(url: String): Boolean {
        return runCatching {
            val uri = url.toUri()
            !uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }
}
