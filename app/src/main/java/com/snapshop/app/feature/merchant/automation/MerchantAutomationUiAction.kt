package com.snapshop.app.feature.merchant.automation

import android.webkit.WebView

sealed interface MerchantAutomationUiAction {
    data object BackClicked : MerchantAutomationUiAction
    data object ContinuePurchaseClicked : MerchantAutomationUiAction
    data class WebViewReady(val webView: WebView) : MerchantAutomationUiAction
}
