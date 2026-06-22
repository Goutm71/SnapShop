package com.snapshop.app.core.merchant.handlers

class ShopifyHandler : BaseMerchantHandler(
    merchantId = "shopify",
    domains = listOf("myshopify.com", "shopify.com"),
    addToCartSelectors = listOf(
        "button[name='add']",
        ".product-form__submit",
        "[data-action='add-to-cart']",
        "form[action*='/cart/add'] button[type='submit']",
        ".shopify-payment-button__button",
    ),
) {
    override fun canHandle(url: String): Boolean {
        if (super.canHandle(url)) return true
        return runCatching {
            val htmlHint = url.lowercase()
            htmlHint.contains("cdn.shopify.com") || htmlHint.contains("/products/")
        }.getOrDefault(false)
    }

    override fun cartUrl(url: String): String? = originCartUrl(url, "/cart")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/checkout")
}
