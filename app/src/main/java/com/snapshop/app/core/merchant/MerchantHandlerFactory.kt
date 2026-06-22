package com.snapshop.app.core.merchant

import com.snapshop.app.core.merchant.handlers.AjioHandler
import com.snapshop.app.core.merchant.handlers.AmazonHandler
import com.snapshop.app.core.merchant.handlers.AppleStoreHandler
import com.snapshop.app.core.merchant.handlers.CromaHandler
import com.snapshop.app.core.merchant.handlers.FlipkartHandler
import com.snapshop.app.core.merchant.handlers.GenericHandler
import com.snapshop.app.core.merchant.handlers.ShopifyHandler
import com.snapshop.app.core.merchant.handlers.TataNeuHandler
import com.snapshop.app.core.merchant.handlers.VijaySalesHandler
import com.snapshop.app.core.merchant.handlers.WalmartHandler
import com.snapshop.app.core.merchant.handlers.WooCommerceHandler
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MerchantHandlerFactory @Inject constructor(
    private val genericHandler: GenericHandler,
) {
    private val specificHandlers: List<MerchantHandler> = listOf(
        VijaySalesHandler(),
        CromaHandler(),
        ShopifyHandler(),
        WooCommerceHandler(),
        AmazonHandler(),
        WalmartHandler(),
        FlipkartHandler(),
        AjioHandler(),
        TataNeuHandler(),
        AppleStoreHandler(),
    )

    fun getHandler(url: String): MerchantHandler {
        return specificHandlers.firstOrNull { handler -> handler.canHandle(url) } ?: genericHandler
    }
}
