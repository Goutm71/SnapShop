package com.snapshop.app.core.merchant.handlers

class CromaHandler : BaseMerchantHandler(
    merchantId = "croma",
    domains = listOf("croma.com"),
    addToCartSelectors = listOf(
        "#addToCart",
        ".pdp-add-to-cart",
        "button[data-testid='add-to-cart']",
        "button[class*='add-to-cart']",
        ".add-to-basket",
    ),
) {
    override fun cartUrl(url: String): String? = originCartUrl(url, "/cart")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/checkout")
}
