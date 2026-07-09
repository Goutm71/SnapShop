package com.snapshop.app.feature.search.processing

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.snapshop.app.R
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.common.HttpErrorParser
import com.snapshop.app.core.location.LocationPermissionManager
import com.snapshop.app.core.merchant.MerchantRanker
import com.snapshop.app.core.network.ApiException
import com.snapshop.app.core.model.SearchScope
import com.snapshop.app.core.model.VisualSearchResult
import com.snapshop.app.core.model.SearchQuota
import com.snapshop.app.core.navigation.NavTimingTracker
import com.snapshop.app.core.navigation.Searching
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.core.wear.WearNotificationBridge
import com.snapshop.app.data.repository.ProfileRepository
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class SearchingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val itemSearchRepository: ItemSearchRepository,
    private val profileRepository: ProfileRepository,
    private val merchantRanker: MerchantRanker,
    private val wearNotificationBridge: WearNotificationBridge,
    private val locationPermissionManager: LocationPermissionManager,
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
        NavTimingTracker.viewModelInit("Searching")
    }

    fun hasLocationPermission(): Boolean = locationPermissionManager.hasLocationPermission()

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
            val totalSteps = steps.size
            var stepIndex = 0

            updateProcessingState(
                stepIndex = stepIndex,
                steps = steps,
                totalSteps = totalSteps,
            )

            val searchDeferred = async(dispatchers.io) {
                NavTimingTracker.repositoryCallStart("Searching", "searchItem")
                val result = searchWithLocalFallback()
                NavTimingTracker.repositoryCallEnd(
                    "Searching",
                    "searchItem",
                    when (result) {
                        is ApiResult.Success -> "success"
                        is ApiResult.Error -> "error"
                        is ApiResult.Loading -> "loading"
                    },
                )
                result
            }

            while (isActive && !searchDeferred.isCompleted) {
                if (stepIndex < steps.lastIndex) {
                    delay(stepDelayForIndex(stepIndex))
                    if (!isActive || searchDeferred.isCompleted) break
                    stepIndex++
                    updateProcessingState(
                        stepIndex = stepIndex,
                        steps = steps,
                        totalSteps = totalSteps,
                    )
                } else {
                    updateProcessingState(
                        stepIndex = stepIndex,
                        steps = steps,
                        totalSteps = totalSteps,
                        showAlmostThere = false,
                    )
                    delay(FINAL_STEP_ROTATE_MS / 2)
                    if (!isActive || searchDeferred.isCompleted) break

                    updateProcessingState(
                        stepIndex = stepIndex,
                        steps = steps,
                        totalSteps = totalSteps,
                        showAlmostThere = true,
                    )
                    delay(FINAL_STEP_ROTATE_MS / 2)
                }
            }

            updateProcessingState(
                stepIndex = steps.lastIndex,
                steps = steps,
                totalSteps = totalSteps,
            )

            when (val result = searchDeferred.await()) {
                is ApiResult.Success -> handleSearchSuccess(result.data)
                is ApiResult.Error -> setError(
                    message = result.message,
                    type = mapErrorType(result.message),
                )
                is ApiResult.Loading -> Unit
            }
        }
    }

    private suspend fun searchWithLocalFallback(): ApiResult<VisualSearchResult> {
        val localResult = itemSearchRepository.searchItem(
            imageUri = imageUri,
            scope = SearchScope.LOCAL,
        )
        if (shouldFallbackToWorldwide(localResult)) {
            return itemSearchRepository.searchItem(
                imageUri = imageUri,
                scope = SearchScope.WORLDWIDE,
            )
        }
        return localResult
    }

    private fun shouldFallbackToWorldwide(localResult: ApiResult<VisualSearchResult>): Boolean {
        return when (localResult) {
            is ApiResult.Success -> localResult.data is VisualSearchResult.NoMatch
            is ApiResult.Error -> !isUnauthorizedError(localResult.cause)
            is ApiResult.Loading -> false
        }
    }

    private fun isUnauthorizedError(cause: Throwable?): Boolean {
        if (cause == null) return false
        if (HttpErrorParser.isUnauthorized(cause)) return true
        if (cause is ApiException && cause.statusCode != null) {
            return HttpErrorParser.isUnauthorizedStatus(cause.statusCode)
        }
        return false
    }

    private fun updateProcessingState(
        stepIndex: Int,
        steps: List<String>,
        totalSteps: Int,
        showAlmostThere: Boolean = false,
    ) {
        val currentStep = when {
            showAlmostThere -> context.getString(R.string.searching_step_almost_there)
            steps.isEmpty() -> ""
            else -> steps[stepIndex.coerceIn(0, steps.lastIndex)]
        }

        _uiState.update {
            SearchingUiState.Processing(
                imageUri = imageUri,
                progress = stepIndex + 1,
                totalSteps = totalSteps,
                currentStep = currentStep,
            )
        }
    }

    private fun stepDelayForIndex(stepIndex: Int): Long {
        return when (stepIndex) {
            0 -> STEP_UPLOAD_MS
            1 -> STEP_ANALYZE_MS
            2 -> STEP_CATEGORY_MS
            3 -> STEP_MATCHES_MS
            4 -> STEP_PRICES_MS
            else -> STEP_DEFAULT_MS
        }
    }

    private suspend fun handleSearchSuccess(result: VisualSearchResult) {
        when (result) {
            is VisualSearchResult.Match -> {
                applySearchQuotaToProfile(result.searchQuota)
                when (val searchResult = itemSearchRepository.getSearchResult(result.resultId)) {
                    is ApiResult.Success -> {
                        val productResult = searchResult.data
                        val bestOption = merchantRanker.selectBestForResult(productResult)
                        val merchantUrl = bestOption?.buyUrl.orEmpty()
                        val merchantName = bestOption?.name?.takeIf { it.isNotBlank() }
                            ?: productResult.vendor

                        _uiState.update { SearchingUiState.Success(resultId = result.resultId) }
                        notifyWearSearchCompleted(
                            resultId = result.resultId,
                            title = productResult.title,
                        )

                        if (isValidUrl(merchantUrl)) {
                            sendEvent(
                                SearchingUiEvent.NavigateToMerchantAutomation(
                                    merchantUrl = merchantUrl,
                                    merchantName = merchantName,
                                    resultId = result.resultId,
                                ),
                            )
                        } else {
                            sendEvent(SearchingUiEvent.NavigateToSearchResult(result.resultId))
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update { SearchingUiState.Success(resultId = result.resultId) }
                        notifyWearSearchCompleted(resultId = result.resultId, title = "")
                        sendEvent(SearchingUiEvent.NavigateToSearchResult(result.resultId))
                    }
                    is ApiResult.Loading -> Unit
                }
            }
            VisualSearchResult.NoMatch -> {
                _uiState.update { SearchingUiState.NoMatch }
                sendEvent(SearchingUiEvent.NavigateToNoMatch)
            }
        }
    }

    private fun applySearchQuotaToProfile(searchQuota: SearchQuota?) {
        val quota = searchQuota ?: return
        profileRepository.cachedProfile()?.let { user ->
            profileRepository.cacheProfile(
                user.copy(
                    snapsUsed = quota.used,
                    snapsTotal = quota.total,
                ),
            )
        }
    }

    private fun isValidUrl(url: String): Boolean {
        return runCatching {
            val uri = url.toUri()
            !uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

    private fun notifyWearSearchCompleted(resultId: String, title: String) {
        viewModelScope.launch(dispatchers.io) {
            wearNotificationBridge.notifySearchCompleted(
                resultId = resultId,
                title = title.ifBlank { "Search result" },
            )
            if (title.isNotBlank()) {
                wearNotificationBridge.notifyProductFound(resultId, title)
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
        const val STEP_UPLOAD_MS = 2_000L
        const val STEP_ANALYZE_MS = 2_500L
        const val STEP_CATEGORY_MS = 3_000L
        const val STEP_MATCHES_MS = 3_500L
        const val STEP_PRICES_MS = 4_000L
        const val STEP_DEFAULT_MS = 3_000L
        const val FINAL_STEP_ROTATE_MS = 2_800L
    }
}
