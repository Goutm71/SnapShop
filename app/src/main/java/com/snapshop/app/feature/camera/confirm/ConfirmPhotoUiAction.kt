package com.snapshop.app.feature.camera.confirm

sealed interface ConfirmPhotoUiAction {
    data object BackClicked : ConfirmPhotoUiAction
    data object RetakePhotoClicked : ConfirmPhotoUiAction
    data object FindMyItemClicked : ConfirmPhotoUiAction
}
