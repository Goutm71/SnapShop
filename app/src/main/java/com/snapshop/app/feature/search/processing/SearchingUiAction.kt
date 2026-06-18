package com.snapshop.app.feature.search.processing

sealed interface SearchingUiAction {
    data object Start : SearchingUiAction
    data object CloseClicked : SearchingUiAction
    data object Retry : SearchingUiAction
}
