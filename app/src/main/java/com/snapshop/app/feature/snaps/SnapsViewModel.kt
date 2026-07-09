package com.snapshop.app.feature.snaps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.model.Snap
import com.snapshop.app.core.util.DispatcherProvider
import com.snapshop.app.core.wear.WearSearchHistoryPublisher
import com.snapshop.app.data.repository.AuthRepository
import com.snapshop.app.data.repository.HistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.snapshop.app.core.common.sendUiEvent
import javax.inject.Inject

@HiltViewModel
class SnapsViewModel @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val authRepository: AuthRepository,
    private val wearSearchHistoryPublisher: WearSearchHistoryPublisher,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SnapsUiState())
    val uiState: StateFlow<SnapsUiState> = _uiState.asStateFlow()

    private var allSnaps = emptyList<Snap>()
    private var historyJob: Job? = null

    private val _uiEvent = Channel<SnapsUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onAction(action: SnapsUiAction) {
        when (action) {
            is SnapsUiAction.SearchQueryChanged -> {
                val filtered = filterSnaps(allSnaps, action.query)
                _uiState.update {
                    it.copy(
                        searchQuery = action.query,
                        snaps = filtered,
                    )
                }
            }
            is SnapsUiAction.SnapClicked -> {
                sendEvent(SnapsUiEvent.NavigateToSnapDetails(action.snapId))
            }
        }
    }

    private fun filterSnaps(snaps: List<Snap>, query: String): List<Snap> =
        if (query.isBlank()) {
            snaps
        } else {
            snaps.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.brand.contains(query, ignoreCase = true)
            }
        }

    fun loadHistory(force: Boolean = false) {
        if (!force && allSnaps.isNotEmpty()) return

        historyJob?.cancel()
        historyJob = viewModelScope.launch(dispatchers.io) {
            historyRepository.getHistory().collect { result ->
                when (result) {
                    is ApiResult.Loading -> {
                        if (force || allSnaps.isEmpty()) {
                            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                        }
                    }
                    is ApiResult.Success -> {
                        allSnaps = result.data
                        val query = _uiState.value.searchQuery
                        _uiState.update {
                            it.copy(
                                snaps = filterSnaps(result.data, query),
                                isLoading = false,
                                errorMessage = null,
                            )
                        }
                        syncWearHistory(result.data)
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

        private fun sendEvent(event: SnapsUiEvent) {
        _uiEvent.sendUiEvent(event)
    }

    private fun syncWearHistory(snaps: List<Snap>) {
        viewModelScope.launch(dispatchers.io) {
            val isAuthenticated = authRepository.isAuthenticated.first()
            wearSearchHistoryPublisher.publish(snaps, isAuthenticated)
        }
    }
}
