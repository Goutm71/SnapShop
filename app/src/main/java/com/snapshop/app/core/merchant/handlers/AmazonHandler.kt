package com.snapshop.app.core.merchant.handlers

class AmazonHandler : BaseMerchantHandler(
    merchantId = "amazon",
    domains = listOf("amazon.in", "amazon.com", "amazon.co.uk", "amazon.de"),
    addToCartSelectors = listOf(
        "#add-to-cart-button",
        "#submit.add-to-cart-button",
        "input#add-to-cart-button",
        "#addToCart",
        "button[id*='add-to-cart']",
    ),
) {
    override fun cartUrl(url: String): String? = originCartUrl(url, "/gp/cart/view.html")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/gp/buy/spc/handlers/display.html")
}
