package com.snapshop.app.feature.search.processing

import android.net.Uri
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.ProductSearchResult
import com.snapshop.app.core.model.SearchQuota
import com.snapshop.app.core.model.SearchScope
import com.snapshop.app.core.model.VisualSearchResult

interface ItemSearchRepository {
    suspend fun searchItem(
        imageUri: Uri,
        scope: SearchScope,
    ): ApiResult<VisualSearchResult>

    suspend fun getSearchResult(
        resultId: String,
    ): ApiResult<ProductSearchResult>

    fun getCachedSearchQuota(): SearchQuota?
}
