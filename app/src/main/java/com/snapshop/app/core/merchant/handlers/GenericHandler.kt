package com.snapshop.app.core.merchant.handlers

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GenericHandler @Inject constructor() : BaseMerchantHandler(
    merchantId = "generic",
    domains = emptyList(),
    addToCartSelectors = listOf(
        "button[type='submit']",
        ".add-to-cart",
        ".addtocart",
        ".btn-cart",
        ".buy-now",
        ".buy-now-button",
        "[data-testid*='cart']",
        "[data-testid*='buy']",
        "[aria-label*='cart']",
        "[aria-label*='Cart']",
        "[aria-label*='add to cart']",
        "[aria-label*='Add to cart']",
        "[aria-label*='buy now']",
        "[aria-label*='Buy now']",
        "button[name='add']",
        ".single_add_to_cart_button",
    ),
    purchaseButtonLabels = listOf(
        "add to cart",
        "buy now",
        "buy it now",
        "checkout now",
        "check out",
        "proceed to checkout",
        "purchase",
    ),
) {
    override fun canHandle(url: String): Boolean = true

    override fun cartUrl(url: String): String? = originCartUrl(url)

    override fun checkoutUrl(url: String): String? = originCheckoutUrl(url)
}
