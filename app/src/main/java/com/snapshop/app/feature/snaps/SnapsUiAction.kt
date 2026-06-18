package com.snapshop.app.feature.snaps

sealed interface SnapsUiAction {
    data class SearchQueryChanged(val query: String) : SnapsUiAction
    data class SnapClicked(val snapId: String) : SnapsUiAction
}
