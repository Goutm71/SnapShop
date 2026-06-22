package com.snapshop.app.wear.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.snapshop.app.wear.phone.PhoneActionLauncher

class HomeViewModelFactory(
    private val phoneActionLauncher: PhoneActionLauncher,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(phoneActionLauncher) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
