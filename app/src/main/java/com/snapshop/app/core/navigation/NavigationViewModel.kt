package com.snapshop.app.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snapshop.app.core.datastore.UserPreferencesDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NavigationViewModel @Inject constructor(
    private val userPreferences: UserPreferencesDataStore,
) : ViewModel() {

    val selectedBottomNavTab = userPreferences.selectedBottomNavTab
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    fun saveSelectedBottomNavTab(tabKey: String) {
        viewModelScope.launch {
            userPreferences.saveSelectedBottomNavTab(tabKey)
        }
    }
}
