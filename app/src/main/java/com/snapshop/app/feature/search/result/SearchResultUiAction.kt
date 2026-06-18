package com.snapshop.app.feature.search.result

sealed interface SearchResultUiAction {
    data object CloseClicked : SearchResultUiAction
    data object OrderNowClicked : SearchResultUiAction
    data object ConfirmOrderClicked : SearchResultUiAction
    data object DismissOrderConfirmation : SearchResultUiAction
    data object SearchAnotherItemClicked : SearchResultUiAction
    data object ToggleDescription : SearchResultUiAction
    data object Retry : SearchResultUiAction
}
