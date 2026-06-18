package com.snapshop.app.feature.profile.privacy

sealed interface PrivacyPolicyUiAction {
    data object BackClicked : PrivacyPolicyUiAction
    data class TabSelected(val tab: PrivacyTab) : PrivacyPolicyUiAction
    data object AcceptClicked : PrivacyPolicyUiAction
}
