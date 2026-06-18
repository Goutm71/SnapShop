package com.snapshop.app.feature.profile.privacy

import com.snapshop.app.core.model.PageContent

enum class PrivacyTab {
    PRIVACY_POLICY,
    TERMS_OF_USE,
}

data class PrivacyPolicyUiState(
    val selectedTab: PrivacyTab = PrivacyTab.PRIVACY_POLICY,
    val isLoading: Boolean = true,
    val privacyPolicy: PageContent? = null,
    val termsOfUse: PageContent? = null,
) {
    val currentContent: PageContent?
        get() = when (selectedTab) {
            PrivacyTab.PRIVACY_POLICY -> privacyPolicy
            PrivacyTab.TERMS_OF_USE -> termsOfUse
        }
}
