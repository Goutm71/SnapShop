package com.snapshop.app.feature.search.result

import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.snapshop.app.core.analytics.SearchResultAnalyticsTracker
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.merchant.MerchantRanker
import com.snapshop.app.core.navigation.SearchResult
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.feature.search.processing.ItemSearchRepository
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
class SearchResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val itemSearchRepository: ItemSearchRepository,
    private val analyticsTracker: SearchResultAnalyticsTracker,
    private val merchantRanker: MerchantRanker,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<SearchResult>()

    private val _uiState = MutableStateFlow<SearchResultUiState>(SearchResultUiState.Loading)
    val uiState: StateFlow<SearchResultUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SearchResultUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadResult()
    }

    fun onAction(action: SearchResultUiAction) {
        when (action) {
            SearchResultUiAction.CloseClicked -> Unit
            SearchResultUiAction.OrderNowClicked -> handleOrderNowClicked()
            SearchResultUiAction.ConfirmOrderClicked -> handleConfirmOrder()
            SearchResultUiAction.DismissOrderConfirmation -> dismissOrderConfirmation()
            SearchResultUiAction.SearchAnotherItemClicked -> handleSearchAnotherItem()
            SearchResultUiAction.ToggleDescription -> toggleDescription()
            SearchResultUiAction.Retry -> loadResult()
        }
    }

    private fun loadResult() {
        viewModelScope.launch(dispatchers.io) {
            _uiState.value = SearchResultUiState.Loading
            when (val result = itemSearchRepository.getSearchResult(route.resultId)) {
                is ApiResult.Success -> {
                    _uiState.value = SearchResultUiState.Success(result = result.data)
                    analyticsTracker.trackResultViewed(
                        resultId = result.data.resultId,
                        scope = result.data.scope.name,
                    )
                }
                is ApiResult.Error -> {
                    _uiState.value = SearchResultUiState.Error(
                        message = result.message,
                    )
                }
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun handleOrderNowClicked() {
        val successState = _uiState.value as? SearchResultUiState.Success ?: return
        analyticsTracker.trackOrderNowClicked(
            resultId = successState.result.resultId,
            vendor = successState.result.vendor,
        )
        _uiState.update { current ->
            if (current is SearchResultUiState.Success) {
                current.copy(showOrderConfirmation = true)
            } else {
                current
            }
        }
    }

    private fun handleConfirmOrder() {
        val successState = _uiState.value as? SearchResultUiState.Success ?: return
        val result = successState.result
        dismissOrderConfirmation()

        val bestOption = merchantRanker.selectBestForResult(result)
        val merchantUrl = bestOption?.buyUrl.orEmpty()
        val merchantName = bestOption?.name?.takeIf { it.isNotBlank() } ?: result.vendor

        if (isValidUrl(merchantUrl)) {
            analyticsTracker.trackVendorRedirected(
                resultId = result.resultId,
                vendor = merchantName,
                vendorUrl = merchantUrl,
            )
            sendEvent(
                SearchResultUiEvent.NavigateToMerchantAutomation(
                    merchantUrl = merchantUrl,
                    merchantName = merchantName,
                    resultId = result.resultId,
                ),
            )
        } else {
            sendEvent(SearchResultUiEvent.ShowVendorUnavailable)
        }
    }

    private fun handleSearchAnotherItem() {
        val resultId = (uiState.value as? SearchResultUiState.Success)?.result?.resultId
            ?: route.resultId
        analyticsTracker.trackSearchAnotherItem(resultId)
        sendEvent(SearchResultUiEvent.NavigateToCamera)
    }

    private fun toggleDescription() {
        _uiState.update { current ->
            if (current is SearchResultUiState.Success) {
                current.copy(isDescriptionExpanded = !current.isDescriptionExpanded)
            } else {
                current
            }
        }
    }

    private fun dismissOrderConfirmation() {
        _uiState.update { current ->
            if (current is SearchResultUiState.Success) {
                current.copy(showOrderConfirmation = false)
            } else {
                current
            }
        }
    }

    private fun isValidUrl(url: String): Boolean {
        return runCatching {
            val uri = url.toUri()
            !uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

    private fun sendEvent(event: SearchResultUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
