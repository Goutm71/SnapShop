package com.snapshop.app.feature.snaps.detail

sealed interface SnapDetailsUiEvent {
    data object NavigateBack : SnapDetailsUiEvent
    data class OpenUrl(val url: String) : SnapDetailsUiEvent
}
