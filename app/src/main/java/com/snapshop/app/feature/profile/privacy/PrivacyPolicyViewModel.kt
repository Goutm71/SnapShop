package com.snapshop.app.feature.profile.privacy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.data.repository.PageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrivacyPolicyViewModel @Inject constructor(
    private val pageRepository: PageRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrivacyPolicyUiState())
    val uiState: StateFlow<PrivacyPolicyUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<PrivacyPolicyUiEvent>()
    val uiEvent: SharedFlow<PrivacyPolicyUiEvent> = _uiEvent.asSharedFlow()

    init {
        loadPages()
    }

    fun onAction(action: PrivacyPolicyUiAction) {
        when (action) {
            PrivacyPolicyUiAction.BackClicked,
            PrivacyPolicyUiAction.AcceptClicked,
            -> Unit
            is PrivacyPolicyUiAction.TabSelected -> {
                _uiState.update { it.copy(selectedTab = action.tab) }
            }
        }
    }

    private fun loadPages() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            coroutineScope {
                val privacyDeferred = async { pageRepository.getPrivacyPolicy() }
                val termsDeferred = async { pageRepository.getTermsConditions() }

                val privacyResult = privacyDeferred.await()
                val termsResult = termsDeferred.await()

                val privacyPolicy = (privacyResult as? ApiResult.Success)?.data
                val termsOfUse = (termsResult as? ApiResult.Success)?.data

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        privacyPolicy = privacyPolicy,
                        termsOfUse = termsOfUse,
                    )
                }

                listOf(privacyResult, termsResult)
                    .filterIsInstance<ApiResult.Error>()
                    .firstOrNull()
                    ?.let { error ->
                        sendEvent(PrivacyPolicyUiEvent.ShowToast(error.message))
                    }
            }
        }
    }

    private fun sendEvent(event: PrivacyPolicyUiEvent) {
        _uiEvent.tryEmit(event)
    }
}
