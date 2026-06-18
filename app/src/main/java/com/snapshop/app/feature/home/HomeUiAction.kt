package com.snapshop.app.feature.home

sealed interface HomeUiAction {
    data object Refresh : HomeUiAction
    data object TakePhotoClicked : HomeUiAction
}
