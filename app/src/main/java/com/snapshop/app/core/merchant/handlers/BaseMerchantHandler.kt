package com.snapshop.app.core.merchant.handlers

import com.snapshop.app.core.merchant.MerchantHandler
import com.snapshop.app.core.merchant.MerchantScriptBuilder
import com.snapshop.app.core.merchant.MerchantUrlUtils

abstract class BaseMerchantHandler(
    override val merchantId: String,
    private val domains: List<String>,
    private val addToCartSelectors: List<String>,
    private val purchaseButtonLabels: List<String> = emptyList(),
) : MerchantHandler {

    override fun canHandle(url: String): Boolean {
        return MerchantUrlUtils.hostContains(url, *domains.toTypedArray())
    }

    override fun addToCartScript(): String {
        return MerchantScriptBuilder.purchaseActionScript(
            selectors = addToCartSelectors,
            buttonLabels = purchaseButtonLabels,
        )
    }

    override fun purchaseActionScript(): String = addToCartScript()

    protected fun originCartUrl(url: String, path: String = "/cart"): String? {
        val origin = MerchantUrlUtils.baseOrigin(url) ?: return null
        return MerchantUrlUtils.appendPath(origin, path)
    }

    protected fun originCheckoutUrl(url: String, path: String = "/checkout"): String? {
        val origin = MerchantUrlUtils.baseOrigin(url) ?: return null
        return MerchantUrlUtils.appendPath(origin, path)
    }
}
