package com.snapshop.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.data.repository.AuthRepository
import com.snapshop.app.core.wear.WearSearchHistoryPublisher
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val wearSearchHistoryPublisher: WearSearchHistoryPublisher,
) : ViewModel() {

    val isAuthenticated: StateFlow<Boolean> = authRepository.isAuthenticated
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    init {
        viewModelScope.launch {
            authRepository.isAuthenticated.collect { isAuthenticated ->
                wearSearchHistoryPublisher.publishSession(isAuthenticated)
            }
        }
    }
}
