package com.snapshop.app.wear.feature.home

data class HomeUiState(
    val isOpeningPhone: Boolean = false,
    val phoneActionMessage: String? = null,
)

sealed interface HomeUiAction {
    data object ScanOnPhoneClicked : HomeUiAction
    data object RecentSearchesClicked : HomeUiAction
    data object DismissMessage : HomeUiAction
}

sealed interface HomeUiEvent {
    data object NavigateToRecentSearches : HomeUiEvent
}
