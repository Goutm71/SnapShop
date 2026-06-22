package com.snapshop.app.wear.feature.details

data class SearchDetailsUiState(
    val title: String,
    val timestamp: Long,
    val isOpeningPhone: Boolean = false,
    val phoneActionMessage: String? = null,
)

sealed interface SearchDetailsUiAction {
    data object ContinueOnPhoneClicked : SearchDetailsUiAction
    data object DismissMessage : SearchDetailsUiAction
}
