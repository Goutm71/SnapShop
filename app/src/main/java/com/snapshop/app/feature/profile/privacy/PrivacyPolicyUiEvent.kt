package com.snapshop.app.feature.profile.privacy

sealed interface PrivacyPolicyUiEvent {
    data object NavigateBack : PrivacyPolicyUiEvent
    data class ShowToast(val message: String) : PrivacyPolicyUiEvent
}
