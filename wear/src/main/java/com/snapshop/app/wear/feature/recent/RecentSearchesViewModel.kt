package com.snapshop.app.wear.feature.recent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.wear.data.WearDataLayerRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecentSearchesViewModel(
    private val dataLayerRepository: WearDataLayerRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecentSearchesUiState())
    val uiState: StateFlow<RecentSearchesUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<RecentSearchesUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        viewModelScope.launch {
            dataLayerRepository.observeRecentSearches().collect { payload ->
                _uiState.update {
                    it.copy(
                        searches = dataLayerRepository.recentSearches(payload),
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun onAction(action: RecentSearchesUiAction) {
        when (action) {
            is RecentSearchesUiAction.SearchClicked -> {
                sendEvent(
                    RecentSearchesUiEvent.NavigateToDetails(
                        searchId = action.search.id,
                        title = action.search.title,
                        timestamp = action.search.timestamp,
                    ),
                )
            }
        }
    }

    private fun sendEvent(event: RecentSearchesUiEvent) {
        viewModelScope.launch { _uiEvent.send(event) }
    }
}
