package com.snapshop.app.feature.snaps.detail

sealed interface SnapDetailsUiAction {
    data object CloseClicked : SnapDetailsUiAction
    data object OrderNowClicked : SnapDetailsUiAction
}
