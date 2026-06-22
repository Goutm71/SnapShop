package com.snapshop.app.core.merchant

interface MerchantHandler {
    val merchantId: String

    fun canHandle(url: String): Boolean

    fun addToCartScript(): String

    fun purchaseActionScript(): String = addToCartScript()

    fun cartUrl(url: String): String?

    fun checkoutUrl(url: String): String?
}
