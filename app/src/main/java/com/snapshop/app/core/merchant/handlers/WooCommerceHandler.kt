package com.snapshop.app.core.merchant.handlers

class WooCommerceHandler : BaseMerchantHandler(
    merchantId = "woocommerce",
    domains = emptyList(),
    addToCartSelectors = listOf(
        ".single_add_to_cart_button",
        "button.add_to_cart_button",
        "button[name='add-to-cart']",
        ".add-to-cart-button",
        "form.cart button[type='submit']",
    ),
) {
    override fun canHandle(url: String): Boolean {
        val lowered = url.lowercase()
        return lowered.contains("/product/") ||
            lowered.contains("add-to-cart") ||
            lowered.contains("woocommerce")
    }

    override fun cartUrl(url: String): String? = originCartUrl(url, "/cart")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/checkout")
}
