package com.snapshop.app.core.wear

import android.content.Intent
import com.snapshop.wear.shared.WearSyncContract
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class WearPhoneNavigationCoordinator @Inject constructor() {

    private val _pendingAction = MutableStateFlow<WearPhoneAction?>(null)
    val pendingAction: StateFlow<WearPhoneAction?> = _pendingAction.asStateFlow()

    fun handleIntent(intent: Intent?) {
        val action = when (intent?.action) {
            WearSyncContract.ACTION_OPEN_CAMERA -> WearPhoneAction.OpenCamera
            WearSyncContract.ACTION_OPEN_SEARCH_RESULT -> {
                val resultId = intent.getStringExtra(WearSyncContract.EXTRA_RESULT_ID)
                if (resultId.isNullOrBlank()) return
                WearPhoneAction.OpenSearchResult(resultId)
            }
            WearSyncContract.ACTION_OPEN_APP -> WearPhoneAction.OpenApp
            else -> null
        }
        if (action != null) {
            _pendingAction.value = action
        }
    }

    fun consumeAction() {
        _pendingAction.value = null
    }
}
