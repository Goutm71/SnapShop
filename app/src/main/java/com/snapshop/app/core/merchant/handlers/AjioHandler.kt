package com.snapshop.app.core.merchant.handlers

class AjioHandler : BaseMerchantHandler(
    merchantId = "ajio",
    domains = listOf("ajio.com"),
    addToCartSelectors = listOf(
        ".btn-gold",
        ".add-to-bag",
        "[class*='add-to-bag']",
        "button[class*='add-to-bag']",
        "[data-testid*='add-to-bag']",
    ),
) {
    override fun cartUrl(url: String): String? = originCartUrl(url, "/cart")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/checkout")
}
