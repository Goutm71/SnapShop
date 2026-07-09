package com.snapshop.app.feature.profile.edit

sealed interface EditProfileUiAction {
    data class NameChanged(val name: String) : EditProfileUiAction
    data class EmailChanged(val email: String) : EditProfileUiAction
    data class MobileNumberChanged(val mobileNumber: String) : EditProfileUiAction
    data class ImageSelected(val imageUri: android.net.Uri) : EditProfileUiAction
    data class OtpChanged(val otp: String) : EditProfileUiAction
    data object AvatarClicked : EditProfileUiAction
    data object VerifyEmailClicked : EditProfileUiAction
    data object VerifyMobileClicked : EditProfileUiAction
    data object VerifyOtpClicked : EditProfileUiAction
    data object DismissOtpSheet : EditProfileUiAction
    data object SaveClicked : EditProfileUiAction
    data object BackClicked : EditProfileUiAction
}
