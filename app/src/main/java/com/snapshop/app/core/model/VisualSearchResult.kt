package com.snapshop.app.core.model

sealed interface VisualSearchResult {
    data class Match(
        val resultId: String,
        val searchQuota: SearchQuota? = null,
    ) : VisualSearchResult

    data object NoMatch : VisualSearchResult
}
