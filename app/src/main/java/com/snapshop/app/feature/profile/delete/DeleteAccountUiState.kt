package com.snapshop.app.feature.profile.delete

data class DeleteAccountUiState(
    val password: String = "",
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val passwordError: String? = null,
)
