package com.snapshop.app.feature.profile.edit

sealed interface EditProfileUiAction {
    data class NameChanged(val name: String) : EditProfileUiAction
    data class EmailChanged(val email: String) : EditProfileUiAction
    data class MobileNumberChanged(val mobileNumber: String) : EditProfileUiAction
    data class ImageSelected(val imageUri: android.net.Uri) : EditProfileUiAction
    data object AvatarClicked : EditProfileUiAction
    data object SaveClicked : EditProfileUiAction
    data object CancelClicked : EditProfileUiAction
}
