package com.snapshop.app.feature.profile

sealed interface ProfileUiAction {
    data object EditAvatarClicked : ProfileUiAction
    data object ChangePasswordClicked : ProfileUiAction
    data object DeleteAccountClicked : ProfileUiAction
    data object PrivacyPolicyClicked : ProfileUiAction
    data object ManageSubscriptionClicked : ProfileUiAction
    data object LogoutClicked : ProfileUiAction
}
