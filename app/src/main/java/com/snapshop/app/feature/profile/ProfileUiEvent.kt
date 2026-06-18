package com.snapshop.app.feature.profile

sealed interface ProfileUiEvent {
    data object NavigateToChangePassword : ProfileUiEvent
    data object NavigateToDeleteAccount : ProfileUiEvent
    data object NavigateToPrivacyPolicy : ProfileUiEvent
    data object NavigateToSubscription : ProfileUiEvent
    data object NavigateToEditProfile : ProfileUiEvent
}
