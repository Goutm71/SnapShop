package com.snapshop.app.core.merchant

interface MerchantAutomationLogger {
    fun logPageLoaded(url: String, merchantId: String)
    fun logAddToCartSuccess(merchantId: String, url: String)
    fun logAddToCartFailed(merchantId: String, url: String, reason: String)
    fun logCartOpened(merchantId: String, url: String)
    fun logCheckoutOpened(merchantId: String, url: String)
    fun logStep(message: String)
}
