package com.snapshop.app.feature.snaps

sealed interface SnapsUiEvent {
    data class NavigateToSnapDetails(val snapId: String) : SnapsUiEvent
}
