package com.snapshop.app.wear.feature.recent

import com.snapshop.wear.shared.WearSearchItem

data class RecentSearchesUiState(
    val searches: List<WearSearchItem> = emptyList(),
    val isLoading: Boolean = true,
)

sealed interface RecentSearchesUiAction {
    data class SearchClicked(val search: WearSearchItem) : RecentSearchesUiAction
}

sealed interface RecentSearchesUiEvent {
    data class NavigateToDetails(
        val searchId: String,
        val title: String,
        val timestamp: Long,
    ) : RecentSearchesUiEvent
}
