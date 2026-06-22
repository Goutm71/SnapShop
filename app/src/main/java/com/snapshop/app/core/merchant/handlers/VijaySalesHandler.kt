package com.snapshop.app.core.merchant.handlers

class VijaySalesHandler : BaseMerchantHandler(
    merchantId = "vijay_sales",
    domains = listOf("vijaysales.com"),
    addToCartSelectors = listOf(
        ".add-to-cart",
        "#add-to-cart",
        "button.add-cart",
        "button[class*='add-to-cart']",
        "[data-action='add-to-cart']",
    ),
) {
    override fun cartUrl(url: String): String? = originCartUrl(url, "/cart")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/checkout")
}
