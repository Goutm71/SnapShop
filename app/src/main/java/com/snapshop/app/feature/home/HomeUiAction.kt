package com.snapshop.app.feature.home

sealed interface HomeUiAction {
    data object Refresh : HomeUiAction
    data object TakePhotoClicked : HomeUiAction
    data object UploadFromGalleryClicked : HomeUiAction
    data class GalleryImageSelected(val uri: android.net.Uri?) : HomeUiAction
    data object MembershipClicked : HomeUiAction
}
