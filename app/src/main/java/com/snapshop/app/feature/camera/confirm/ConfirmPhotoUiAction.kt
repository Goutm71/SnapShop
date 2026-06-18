package com.snapshop.app.feature.camera.confirm

import com.snapshop.app.core.model.SearchScope

sealed interface ConfirmPhotoUiAction {
    data object BackClicked : ConfirmPhotoUiAction
    data object RetakePhotoClicked : ConfirmPhotoUiAction
    data object FindMyItemClicked : ConfirmPhotoUiAction
    data class ScopeSelected(val scope: SearchScope) : ConfirmPhotoUiAction
}
