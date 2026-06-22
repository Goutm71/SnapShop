package com.snapshop.app.wear.feature.recent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.snapshop.app.wear.data.WearDataLayerRepository

class RecentSearchesViewModelFactory(
    private val dataLayerRepository: WearDataLayerRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecentSearchesViewModel::class.java)) {
            return RecentSearchesViewModel(dataLayerRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
