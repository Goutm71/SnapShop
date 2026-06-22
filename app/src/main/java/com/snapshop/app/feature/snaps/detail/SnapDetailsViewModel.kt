package com.snapshop.app.feature.snaps.detail

import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.data.repository.HistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class SnapDetailsViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val savedStateHandle: SavedStateHandle,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    // The snapId argument from navigation route
    private val snapId: String = checkNotNull(savedStateHandle["snapId"])

    private val _uiState = MutableStateFlow<SnapDetailsUiState>(SnapDetailsUiState.Loading)
    val uiState: StateFlow<SnapDetailsUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SnapDetailsUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadSnapDetails()
    }

    fun onAction(action: SnapDetailsUiAction) {
        when (action) {
            SnapDetailsUiAction.CloseClicked -> Unit
            SnapDetailsUiAction.OrderNowClicked -> {
                val state = _uiState.value
                if (state is SnapDetailsUiState.Success) {
                    val snap = state.snap
                    val merchantUrl = snap.productUrl
                    val merchantName = snap.brand.ifBlank { snap.title }

                    if (isValidUrl(merchantUrl)) {
                        sendEvent(
                            SnapDetailsUiEvent.NavigateToMerchantAutomation(
                                merchantUrl = merchantUrl,
                                merchantName = merchantName,
                                resultId = snap.id,
                            ),
                        )
                    } else {
                        sendEvent(SnapDetailsUiEvent.ShowVendorUnavailable)
                    }
                }
            }
        }
    }

    private fun loadSnapDetails() {
        viewModelScope.launch(dispatchers.io) {
            historyRepository.getSnap(snapId).collect { result ->
                when (result) {
                    is ApiResult.Loading -> {
                        _uiState.update { SnapDetailsUiState.Loading }
                    }
                    is ApiResult.Success -> {
                        _uiState.update { SnapDetailsUiState.Success(result.data) }
                    }
                    is ApiResult.Error -> {
                        _uiState.update { SnapDetailsUiState.Error(result.message) }
                    }
                }
            }
        }
    }

    private fun isValidUrl(url: String): Boolean {
        return runCatching {
            val uri = url.toUri()
            !uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

    private fun sendEvent(event: SnapDetailsUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
