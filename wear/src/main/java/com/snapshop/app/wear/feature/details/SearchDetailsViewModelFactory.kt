package com.snapshop.app.wear.feature.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.snapshop.app.wear.phone.PhoneActionLauncher

class SearchDetailsViewModelFactory(
    private val searchId: String,
    private val title: String,
    private val timestamp: Long,
    private val phoneActionLauncher: PhoneActionLauncher,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchDetailsViewModel::class.java)) {
            return SearchDetailsViewModel(
                searchId = searchId,
                title = title,
                timestamp = timestamp,
                phoneActionLauncher = phoneActionLauncher,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
