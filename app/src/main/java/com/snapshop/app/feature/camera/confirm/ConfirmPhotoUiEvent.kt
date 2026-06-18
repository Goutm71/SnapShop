package com.snapshop.app.feature.camera.confirm

import com.snapshop.app.core.model.SearchScope

sealed interface ConfirmPhotoUiEvent {
    data object NavigateBackToCamera : ConfirmPhotoUiEvent
    data object NavigateRetakeToCamera : ConfirmPhotoUiEvent
    data class NavigateToSearching(
        val imageUri: String,
        val searchScope: SearchScope,
    ) : ConfirmPhotoUiEvent
}
