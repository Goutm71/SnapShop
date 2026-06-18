package com.snapshop.app.feature.camera.confirm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.snapshop.app.core.model.SearchScope
import com.snapshop.app.core.model.SearchQuota
import com.snapshop.app.core.navigation.ConfirmPhoto
import com.snapshop.app.data.repository.ProfileRepository
import com.snapshop.app.feature.search.processing.ItemSearchRepository
import com.snapshop.app.core.common.ApiResult
import com.snapshop.app.core.util.DispatcherProvider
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
class ConfirmPhotoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val itemSearchRepository: ItemSearchRepository,
    private val profileRepository: ProfileRepository,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<ConfirmPhoto>()

    private val _uiState = MutableStateFlow(
        ConfirmPhotoUiState(
            imageUri = android.net.Uri.parse(route.imageUri),
            selectedScope = SearchScope.WORLDWIDE,
        ),
    )
    val uiState: StateFlow<ConfirmPhotoUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ConfirmPhotoUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadSearchQuota()
    }

    fun onAction(action: ConfirmPhotoUiAction) {
        when (action) {
            ConfirmPhotoUiAction.BackClicked -> Unit
            ConfirmPhotoUiAction.RetakePhotoClicked -> Unit
            ConfirmPhotoUiAction.FindMyItemClicked -> findMyItem()
            is ConfirmPhotoUiAction.ScopeSelected -> {
                _uiState.update { it.copy(selectedScope = action.scope) }
            }
        }
    }

    private fun loadSearchQuota() {
        itemSearchRepository.getCachedSearchQuota()?.let { quota ->
            applySearchQuota(quota)
            return
        }

        viewModelScope.launch(dispatchers.io) {
            profileRepository.getProfile().collect { result ->
                when (result) {
                    is ApiResult.Success -> {
                        applySearchQuota(
                            SearchQuota(
                                used = result.data.snapsUsed,
                                total = result.data.snapsTotal,
                                remaining = (result.data.snapsTotal - result.data.snapsUsed).coerceAtLeast(0),
                            ),
                        )
                    }
                    is ApiResult.Error,
                    is ApiResult.Loading,
                    -> Unit
                }
            }
        }
    }

    private fun applySearchQuota(quota: SearchQuota) {
        _uiState.update {
            it.copy(
                quotaUsed = quota.used,
                quotaTotal = quota.total,
            )
        }
    }

    private fun findMyItem() {
        val state = _uiState.value
        val imageUri = state.imageUri?.toString() ?: return
        sendEvent(
            ConfirmPhotoUiEvent.NavigateToSearching(
                imageUri = imageUri,
                searchScope = state.selectedScope,
            ),
        )
    }

    private fun sendEvent(event: ConfirmPhotoUiEvent) {
        _uiEvent.sendUiEvent(event)
    }
}
