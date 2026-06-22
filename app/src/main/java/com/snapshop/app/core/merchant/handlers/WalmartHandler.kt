package com.snapshop.app.core.merchant.handlers

class WalmartHandler : BaseMerchantHandler(
    merchantId = "walmart",
    domains = listOf("walmart.com"),
    addToCartSelectors = listOf(
        "button[data-automation-id='add-to-cart']",
        "[data-testid='add-to-cart-button']",
        "button[aria-label*='Add to cart']",
        "button[aria-label*='add to cart']",
        "button[data-dca-id='add_to_cart_button']",
        "button[data-automation-id='buy-now']",
    ),
    purchaseButtonLabels = listOf(
        "add to cart",
        "buy now",
        "checkout now",
        "proceed to checkout",
    ),
) {
    override fun cartUrl(url: String): String? = originCartUrl(url, "/cart")

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url, "/checkout")
}
