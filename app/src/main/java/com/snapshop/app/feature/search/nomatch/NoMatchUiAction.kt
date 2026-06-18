package com.snapshop.app.feature.search.nomatch

sealed interface NoMatchUiAction {
    data object TryNewPhotoClicked : NoMatchUiAction
    data object GoBackHomeClicked : NoMatchUiAction
    data object CloseClicked : NoMatchUiAction
}
