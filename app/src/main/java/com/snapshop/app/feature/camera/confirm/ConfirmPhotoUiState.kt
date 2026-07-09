package com.snapshop.app.feature.camera.confirm

import android.net.Uri

data class ConfirmPhotoUiState(
    val imageUri: Uri? = null,
    val quotaUsed: Int = 6,
    val quotaTotal: Int = 10,
)
