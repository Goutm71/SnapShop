package com.snapshop.app.core.merchant.handlers

class FlipkartHandler : BaseMerchantHandler(
    merchantId = "flipkart",
    domains = listOf("flipkart.com"),
    addToCartSelectors = listOf(
        "button[class*='_2KpZ6l']",
        "button[class*='QqFHMw']",
        "button[class*='add-to-cart']",
        "#container button",
        "button:where(:not([disabled]))",
    ),
) {
    override fun cartUrl(url: String): String? = originCartUrl(url, "/viewcart")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/checkout/init")
}
