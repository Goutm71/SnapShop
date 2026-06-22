package com.snapshop.app.core.merchant.handlers

class AppleStoreHandler : BaseMerchantHandler(
    merchantId = "apple_store",
    domains = listOf("apple.com"),
    addToCartSelectors = listOf(
        "button[data-autom='add-to-cart']",
        ".button[data-autom='add-to-cart']",
        "button[class*='add-to-cart']",
        "[data-autom*='add-to-cart']",
    ),
) {
    override fun cartUrl(url: String): String? = originCartUrl(url, "/shop/bag")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/shop/checkout")
}
