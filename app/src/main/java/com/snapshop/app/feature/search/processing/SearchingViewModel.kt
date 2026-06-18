package com.snapshop.app.feature.search.processing

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.snapshop.app.R
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.SearchQuota
import com.snapshop.app.core.model.VisualSearchResult
import com.snapshop.app.core.navigation.Searching
import com.snapshop.app.core.util.DispatcherProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class SearchingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val itemSearchRepository: ItemSearchRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Searching>()
    private val imageUri: Uri = Uri.parse(route.imageUri)

    private val _uiState = MutableStateFlow<SearchingUiState>(SearchingUiState.Idle)
    val uiState: StateFlow<SearchingUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SearchingUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        onAction(SearchingUiAction.Start)
    }

    fun onAction(action: SearchingUiAction) {
        when (action) {
            SearchingUiAction.Start -> startSearch()
            SearchingUiAction.CloseClicked -> cancelSearch()
            SearchingUiAction.Retry -> startSearch()
        }
    }

    fun cancelSearch() {
        searchJob?.cancel()
    }

    private fun startSearch() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch(dispatchers.main) {
            val steps = searchStepLabels()
            var searchQuota = itemSearchRepository.getCachedSearchQuota() ?: defaultSearchQuota()

            _uiState.update {
                SearchingUiState.Processing(
                    imageUri = imageUri,
                    progress = 1,
                    currentStep = steps.first(),
                    searchCountUsed = searchQuota.used,
                    searchCountTotal = searchQuota.total,
                )
            }

            val searchDeferred = async(dispatchers.io) {
                itemSearchRepository.searchItem(
                    imageUri = imageUri,
                    scope = route.searchScope,
                )
            }

            for (index in steps.indices) {
                if (searchDeferred.isCompleted) {
                    searchQuota = latestQuotaFromRepository(searchQuota)
                }

                _uiState.update {
                    SearchingUiState.Processing(
                        imageUri = imageUri,
                        progress = index + 1,
                        currentStep = steps[index],
                        searchCountUsed = searchQuota.used,
                        searchCountTotal = searchQuota.total,
                    )
                }
                if (index < steps.lastIndex) {
                    delay(STEP_INTERVAL_MS)
                }
            }

            when (val result = searchDeferred.await()) {
                is ApiResult.Success -> {
                    val updatedQuota = when (val visualResult = result.data) {
                        is VisualSearchResult.Match -> visualResult.searchQuota
                        VisualSearchResult.NoMatch -> null
                    } ?: itemSearchRepository.getCachedSearchQuota() ?: searchQuota
                    _uiState.update {
                        SearchingUiState.Processing(
                            imageUri = imageUri,
                            progress = steps.size,
                            currentStep = steps.last(),
                            searchCountUsed = updatedQuota.used,
                            searchCountTotal = updatedQuota.total,
                        )
                    }
                    handleSearchSuccess(result.data)
                }
                is ApiResult.Error -> setError(
                    message = result.message,
                    type = mapErrorType(result.message),
                )
                is ApiResult.Loading -> Unit
            }
        }
    }

    private fun latestQuotaFromRepository(fallback: SearchQuota): SearchQuota =
        itemSearchRepository.getCachedSearchQuota() ?: fallback

    private fun defaultSearchQuota(): SearchQuota =
        SearchQuota(used = 0, total = 10, remaining = 10)

    private fun handleSearchSuccess(result: VisualSearchResult) {
        when (result) {
            is VisualSearchResult.Match -> {
                _uiState.update { SearchingUiState.Success(resultId = result.resultId) }
                sendEvent(SearchingUiEvent.NavigateToSearchResult(result.resultId))
            }
            VisualSearchResult.NoMatch -> {
                _uiState.update { SearchingUiState.NoMatch }
                sendEvent(SearchingUiEvent.NavigateToNoMatch)
            }
        }
    }

    private fun setError(message: String, type: SearchingErrorType) {
        _uiState.update {
            SearchingUiState.Error(
                message = message,
                type = type,
            )
        }
    }

    private fun mapErrorType(message: String): SearchingErrorType {
        val normalized = message.lowercase()
        return when {
            normalized.contains("upload") -> SearchingErrorType.UploadFailed
            normalized.contains("timeout") -> SearchingErrorType.Timeout
            normalized.contains("network") -> SearchingErrorType.NetworkError
            normalized.contains("search") -> SearchingErrorType.SearchFailed
            else -> SearchingErrorType.Unknown
        }
    }

    private fun searchStepLabels(): List<String> = listOf(
        context.getString(R.string.searching_step_uploading),
        context.getString(R.string.searching_step_analyzing),
        context.getString(R.string.searching_step_detecting_category),
        context.getString(R.string.searching_step_finding_matches),
        context.getString(R.string.searching_step_comparing_prices),
        context.getString(R.string.searching_step_preparing_result),
    )

    private fun sendEvent(event: SearchingUiEvent) {
        _uiEvent.sendUiEvent(event)
    }

    private companion object {
        const val STEP_INTERVAL_MS = 1_000L
    }
}
