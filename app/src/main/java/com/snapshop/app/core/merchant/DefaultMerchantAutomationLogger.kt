package com.snapshop.app.core.merchant

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultMerchantAutomationLogger @Inject constructor() : MerchantAutomationLogger {

    override fun logPageLoaded(url: String, merchantId: String) {
        Log.d(TAG, "Page Loaded | merchant=$merchantId | url=$url")
    }

    override fun logAddToCartSuccess(merchantId: String, url: String) {
        Log.d(TAG, "Add To Cart Success | merchant=$merchantId | url=$url")
    }

    override fun logAddToCartFailed(merchantId: String, url: String, reason: String) {
        Log.w(TAG, "Add To Cart Failed | merchant=$merchantId | url=$url | reason=$reason")
    }

    override fun logCartOpened(merchantId: String, url: String) {
        Log.d(TAG, "Cart Opened | merchant=$merchantId | url=$url")
    }

    override fun logCheckoutOpened(merchantId: String, url: String) {
        Log.d(TAG, "Checkout Opened | merchant=$merchantId | url=$url")
    }

    override fun logStep(message: String) {
        Log.d(TAG, message)
    }

    private companion object {
        const val TAG = "MerchantAutomation"
    }
}
