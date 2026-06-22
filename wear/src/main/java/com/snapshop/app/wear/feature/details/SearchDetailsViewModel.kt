package com.snapshop.app.wear.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.wear.phone.PhoneActionLauncher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchDetailsViewModel(
    private val searchId: String,
    title: String,
    timestamp: Long,
    private val phoneActionLauncher: PhoneActionLauncher,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchDetailsUiState(
            title = title,
            timestamp = timestamp,
        ),
    )
    val uiState: StateFlow<SearchDetailsUiState> = _uiState.asStateFlow()

    fun onAction(action: SearchDetailsUiAction) {
        when (action) {
            SearchDetailsUiAction.ContinueOnPhoneClicked -> openOnPhone()
            SearchDetailsUiAction.DismissMessage -> _uiState.update { it.copy(phoneActionMessage = null) }
        }
    }

    private fun openOnPhone() {
        viewModelScope.launch {
            _uiState.update { it.copy(isOpeningPhone = true, phoneActionMessage = null) }
            val opened = phoneActionLauncher.openSearchResultOnPhone(searchId)
            _uiState.update {
                it.copy(
                    isOpeningPhone = false,
                    phoneActionMessage = if (opened) null else "Phone unavailable",
                )
            }
        }
    }
}
