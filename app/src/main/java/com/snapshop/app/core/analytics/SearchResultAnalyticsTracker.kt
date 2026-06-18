package com.snapshop.app.core.analytics

interface SearchResultAnalyticsTracker {
    fun trackResultViewed(resultId: String, scope: String)
    fun trackOrderNowClicked(resultId: String, vendor: String)
    fun trackVendorRedirected(resultId: String, vendor: String, vendorUrl: String)
    fun trackSearchAnotherItem(resultId: String)
}
