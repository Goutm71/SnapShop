package com.snapshop.app.core.analytics

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultSearchResultAnalyticsTracker @Inject constructor() : SearchResultAnalyticsTracker {

    override fun trackResultViewed(resultId: String, scope: String) {
        logEvent("result_viewed", resultId = resultId, scope = scope)
    }

    override fun trackOrderNowClicked(resultId: String, vendor: String) {
        logEvent("order_now_clicked", resultId = resultId, vendor = vendor)
    }

    override fun trackVendorRedirected(resultId: String, vendor: String, vendorUrl: String) {
        logEvent(
            "vendor_redirected",
            resultId = resultId,
            vendor = vendor,
            vendorUrl = vendorUrl,
        )
    }

    override fun trackSearchAnotherItem(resultId: String) {
        logEvent("search_another_item", resultId = resultId)
    }

    private fun logEvent(
        event: String,
        resultId: String? = null,
        scope: String? = null,
        vendor: String? = null,
        vendorUrl: String? = null,
    ) {
        Log.d(
            TAG,
            buildString {
                append("event=$event")
                resultId?.let { append(", resultId=$it") }
                scope?.let { append(", scope=$it") }
                vendor?.let { append(", vendor=$it") }
                vendorUrl?.let { append(", vendorUrl=$it") }
            },
        )
    }

    private companion object {
        const val TAG = "SearchResultAnalytics"
    }
}
