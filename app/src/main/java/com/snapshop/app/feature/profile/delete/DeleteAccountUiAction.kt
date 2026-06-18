package com.snapshop.app.feature.profile.delete

sealed interface DeleteAccountUiAction {
    data class PasswordChanged(val password: String) : DeleteAccountUiAction
    data object DeleteClicked : DeleteAccountUiAction
    data object BackClicked : DeleteAccountUiAction
}
