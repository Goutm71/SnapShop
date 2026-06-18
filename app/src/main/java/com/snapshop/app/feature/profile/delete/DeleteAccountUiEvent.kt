package com.snapshop.app.feature.profile.delete

sealed interface DeleteAccountUiEvent {
    data object NavigateBack : DeleteAccountUiEvent
    data object NavigateToSplash : DeleteAccountUiEvent
    data class ShowError(val message: String) : DeleteAccountUiEvent
}
