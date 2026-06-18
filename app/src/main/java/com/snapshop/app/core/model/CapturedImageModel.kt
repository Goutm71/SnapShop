package com.snapshop.app.core.model

import android.net.Uri

data class CapturedImageModel(
    val uri: Uri,
    val filePath: String,
    val mimeType: String,
    val sizeBytes: Long,
)
