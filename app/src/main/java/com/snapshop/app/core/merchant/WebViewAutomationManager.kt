package com.snapshop.app.core.merchant

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.snapshop.app.core.util.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class WebViewAutomationManager(
    private val webView: WebView,
    private val handlerFactory: MerchantHandlerFactory,
    private val logger: MerchantAutomationLogger,
    private val coroutineScope: CoroutineScope,
    private val dispatchers: DispatcherProvider,
    private val onPhaseChanged: (AutomationPhase) -> Unit,
    private val onAutomationFailed: () -> Unit,
) {
    private var currentHandler: MerchantHandler? = null
    private var productPageUrl: String? = null
    private var automationJob: Job? = null
    private var isAutomationComplete = false
    private var awaitingNavigation = false
    private var hasRunProductAutomation = false

    private val primaryWebViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            return false
        }

        @Deprecated("Deprecated in Java")
        override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
            return false
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            if (!url.isNullOrBlank() && !isAutomationComplete) {
                onPhaseChanged(resolveLoadingPhase(url))
            }
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            if (!url.isNullOrBlank() && !awaitingNavigation) {
                handlePageFinished(url)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun setup() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            javaScriptCanOpenWindowsAutomatically = true
            loadWithOverviewMode = true
            useWideViewPort = true
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
            setSupportMultipleWindows(false)
            mediaPlaybackRequiresUserGesture = false
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress == PROGRESS_COMPLETE && !awaitingNavigation && !hasRunProductAutomation) {
                    val url = view?.url.orEmpty()
                    if (url.isNotBlank()) {
                        handlePageFinished(url)
                    }
                }
            }
        }

        webView.webViewClient = primaryWebViewClient
    }

    fun start(url: String) {
        productPageUrl = url
        isAutomationComplete = false
        hasRunProductAutomation = false
        onPhaseChanged(AutomationPhase.LoadingPage)
        webView.loadUrl(url)
    }

    fun release() {
        automationJob?.cancel()
        automationJob = null
        webView.stopLoading()
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
    }

    private fun handlePageFinished(url: String) {
        if (isAutomationComplete) return

        val handler = handlerFactory.getHandler(url)
        currentHandler = handler
        logger.logPageLoaded(url = url, merchantId = handler.merchantId)

        if (productPageUrl == null || hasRunProductAutomation) return
        if (automationJob?.isActive == true) return

        hasRunProductAutomation = true
        automationJob = coroutineScope.launch(dispatchers.main) {
            onPhaseChanged(AutomationPhase.LoadingPage)
            waitForPageReady()
            runAutomationFlow(url = url, handler = handler)
        }
    }

    private suspend fun runAutomationFlow(url: String, handler: MerchantHandler) {
        onPhaseChanged(AutomationPhase.AddingToCart)

        val purchaseSucceeded = executeWithRetry(
            script = handler.purchaseActionScript(),
            merchantId = handler.merchantId,
            url = url,
            onSuccess = {
                logger.logAddToCartSuccess(merchantId = handler.merchantId, url = url)
                onPhaseChanged(AutomationPhase.AddToCartSuccess)
            },
            onFailure = { reason ->
                logger.logAddToCartFailed(
                    merchantId = handler.merchantId,
                    url = url,
                    reason = reason,
                )
                onPhaseChanged(AutomationPhase.AddToCartFailed)
            },
        )

        if (!purchaseSucceeded) {
            failAutomation()
            return
        }

        onPhaseChanged(AutomationPhase.WaitingForNavigation)
        waitForPostActionNavigation(productUrl = url)

        val currentUrl = webView.url.orEmpty()
        when {
            isCheckoutUrl(currentUrl) -> {
                logger.logCheckoutOpened(merchantId = handler.merchantId, url = currentUrl)
                onPhaseChanged(AutomationPhase.CheckoutOpened)
                completeAutomation()
                return
            }
            isCartUrl(currentUrl) -> {
                logger.logCartOpened(merchantId = handler.merchantId, url = currentUrl)
                onPhaseChanged(AutomationPhase.CartOpened)
                openCheckoutIfPossible(handler = handler, productUrl = url)
                completeAutomation()
                return
            }
        }

        val cartOpened = navigateToUrl(
            targetUrl = handler.cartUrl(url),
            phase = AutomationPhase.OpeningCart,
        ) { cartUrl ->
            logger.logCartOpened(merchantId = handler.merchantId, url = cartUrl)
            onPhaseChanged(AutomationPhase.CartOpened)
        }

        if (cartOpened == null) {
            completeAutomation()
            return
        }

        openCheckoutIfPossible(handler = handler, productUrl = url)
        completeAutomation()
    }

    private suspend fun openCheckoutIfPossible(handler: MerchantHandler, productUrl: String) {
        val currentUrl = webView.url.orEmpty()
        if (isCheckoutUrl(currentUrl)) {
            logger.logCheckoutOpened(merchantId = handler.merchantId, url = currentUrl)
            onPhaseChanged(AutomationPhase.CheckoutOpened)
            return
        }

        val checkoutClicked = executeWithRetry(
            script = handler.purchaseActionScript(),
            merchantId = handler.merchantId,
            url = currentUrl,
            onSuccess = {
                logger.logStep("Checkout action clicked on cart page | merchant=${handler.merchantId}")
            },
            onFailure = { reason ->
                logger.logStep("Checkout action not found on cart page | reason=$reason")
            },
        )

        if (checkoutClicked) {
            onPhaseChanged(AutomationPhase.WaitingForNavigation)
            waitForPostActionNavigation(productUrl = productUrl)
            val navigatedUrl = webView.url.orEmpty()
            if (isCheckoutUrl(navigatedUrl)) {
                logger.logCheckoutOpened(merchantId = handler.merchantId, url = navigatedUrl)
                onPhaseChanged(AutomationPhase.CheckoutOpened)
                return
            }
        }

        navigateToUrl(
            targetUrl = handler.checkoutUrl(productUrl),
            phase = AutomationPhase.OpeningCheckout,
        ) { checkoutUrl ->
            logger.logCheckoutOpened(merchantId = handler.merchantId, url = checkoutUrl)
            onPhaseChanged(AutomationPhase.CheckoutOpened)
        }
    }

    private suspend fun navigateToUrl(
        targetUrl: String?,
        phase: AutomationPhase,
        onOpened: (String) -> Unit,
    ): String? {
        val resolvedUrl = targetUrl?.takeIf { it.isNotBlank() } ?: return null
        onPhaseChanged(phase)
        awaitingNavigation = true
        loadUrlAndAwait(resolvedUrl)
        awaitingNavigation = false
        onOpened(resolvedUrl)
        return resolvedUrl
    }

    private suspend fun loadUrlAndAwait(url: String) {
        suspendCancellableCoroutine { continuation ->
            val navigationClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                    if (!finishedUrl.isNullOrBlank()) {
                        webView.webViewClient = primaryWebViewClient
                        if (continuation.isActive) {
                            continuation.resume(Unit)
                        }
                    }
                }
            }
            webView.webViewClient = navigationClient
            webView.loadUrl(url)
        }
        waitForPageReady()
    }

    private suspend fun waitForPageReady() {
        waitForDomReady(maxRetries = MAX_INITIAL_DOM_RETRIES, delayMs = DOM_READY_DELAY_MS)
        delay(PAGE_SETTLE_DELAY_MS)
    }

    private suspend fun waitForPostActionNavigation(productUrl: String) {
        repeat(MAX_NAVIGATION_WAIT_RETRIES) {
            delay(NAVIGATION_POLL_DELAY_MS)
            waitForDomReady(maxRetries = 5, delayMs = DOM_READY_DELAY_MS)
            val currentUrl = webView.url.orEmpty()
            if (currentUrl.isNotBlank() && currentUrl != productUrl) {
                if (isCartUrl(currentUrl) || isCheckoutUrl(currentUrl)) {
                    return
                }
            }
        }
        delay(NAVIGATION_SETTLE_DELAY_MS)
    }

    private suspend fun executeWithRetry(
        script: String,
        merchantId: String,
        url: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit,
    ): Boolean {
        repeat(MAX_DOM_LOOKUP_RETRIES) { attempt ->
            val domReady = waitForDomReady()
            if (!domReady) {
                logger.logStep("DOM not ready | attempt=${attempt + 1} | merchant=$merchantId")
            }

            val result = evaluateJavaScriptResult(script)
            when {
                result == SCRIPT_SUCCESS -> {
                    onSuccess()
                    return true
                }
                result.startsWith(SCRIPT_ERROR_PREFIX) -> {
                    onFailure(result.removePrefix(SCRIPT_ERROR_PREFIX))
                }
                else -> {
                    onFailure(result.ifBlank { SCRIPT_NOT_FOUND })
                }
            }
            delay(RETRY_DELAY_MS)
        }
        onFailure(SCRIPT_NOT_FOUND)
        return false
    }

    private suspend fun waitForDomReady(
        maxRetries: Int = MAX_DOM_READY_RETRIES,
        delayMs: Long = DOM_READY_DELAY_MS,
    ): Boolean {
        repeat(maxRetries) {
            val result = evaluateJavaScriptResult(MerchantScriptBuilder.domReadyScript())
            if (result == DOM_READY_STATE) {
                return true
            }
            delay(delayMs)
        }
        return false
    }

    private suspend fun evaluateJavaScriptResult(script: String): String {
        return suspendCancellableCoroutine { continuation ->
            runCatching {
                webView.evaluateJavascript(script) { rawResult ->
                    if (continuation.isActive) {
                        continuation.resume(sanitizeJsResult(rawResult))
                    }
                }
            }.onFailure { error ->
                logger.logStep("evaluateJavascript failed: ${error.message}")
                if (continuation.isActive) {
                    continuation.resume("$SCRIPT_ERROR_PREFIX${error.message}")
                }
            }
        }
    }

    private fun resolveLoadingPhase(url: String): AutomationPhase {
        return when {
            isCheckoutUrl(url) -> AutomationPhase.OpeningCheckout
            isCartUrl(url) -> AutomationPhase.OpeningCart
            else -> AutomationPhase.LoadingPage
        }
    }

    private fun isCartUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("/cart") ||
            lower.contains("/bag") ||
            lower.contains("viewcart") ||
            lower.contains("/basket")
    }

    private fun isCheckoutUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("/checkout") ||
            lower.contains("/check-out") ||
            lower.contains("/buy/") ||
            lower.contains("spc/handlers")
    }

    private fun sanitizeJsResult(rawResult: String?): String {
        return rawResult
            ?.trim()
            ?.removeSurrounding("\"")
            ?.replace("\\\"", "\"")
            .orEmpty()
    }

    private fun failAutomation() {
        isAutomationComplete = true
        onPhaseChanged(AutomationPhase.AutomationFailed)
        onAutomationFailed()
    }

    private fun completeAutomation() {
        isAutomationComplete = true
        onPhaseChanged(AutomationPhase.Complete)
    }

    private companion object {
        const val MAX_DOM_LOOKUP_RETRIES = 5
        const val MAX_DOM_READY_RETRIES = 15
        const val MAX_INITIAL_DOM_RETRIES = 25
        const val MAX_NAVIGATION_WAIT_RETRIES = 12
        const val RETRY_DELAY_MS = 500L
        const val DOM_READY_DELAY_MS = 350L
        const val PAGE_SETTLE_DELAY_MS = 1_200L
        const val NAVIGATION_SETTLE_DELAY_MS = 1_000L
        const val NAVIGATION_POLL_DELAY_MS = 400L
        const val PROGRESS_COMPLETE = 100
        const val DOM_READY_STATE = "ready"
        const val SCRIPT_SUCCESS = "success"
        const val SCRIPT_NOT_FOUND = "not_found"
        const val SCRIPT_ERROR_PREFIX = "error:"
    }
}
