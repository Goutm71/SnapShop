package com.snapshop.app.feature.camera.confirm

import android.net.Uri
import com.snapshop.app.core.model.SearchScope

data class ConfirmPhotoUiState(
    val imageUri: Uri? = null,
    val selectedScope: SearchScope = SearchScope.WORLDWIDE,
    val quotaUsed: Int = 6,
    val quotaTotal: Int = 10,
)
