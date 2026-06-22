package com.snapshop.app.core.merchant.handlers

class TataNeuHandler : BaseMerchantHandler(
    merchantId = "tata_neu",
    domains = listOf("tatadigital.com", "tataneu.com"),
    addToCartSelectors = listOf(
        "[data-testid='add-to-cart']",
        ".add-to-cart-btn",
        "button[class*='add-to-cart']",
        "[aria-label*='Add to cart' i]",
    ),
) {
    override fun cartUrl(url: String): String? = originCartUrl(url, "/cart")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/checkout")
}
