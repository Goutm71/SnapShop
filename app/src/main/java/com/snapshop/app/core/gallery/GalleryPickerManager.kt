package com.snapshop.app.core.gallery

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Reusable gallery picker that uses [PickVisualMedia] on Android 13+ and
 * [ActivityResultContracts.GetContent] on older versions.
 * No legacy storage permissions are required.
 */
class GalleryPickerManager(
    private val launchVisualMediaPicker: () -> Unit,
    private val launchLegacyPicker: () -> Unit,
) {
    fun launchGalleryPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launchVisualMediaPicker()
        } else {
            launchLegacyPicker()
        }
    }
}

@Composable
fun rememberGalleryPickerManager(
    onImageSelected: (Uri?) -> Unit,
): GalleryPickerManager {
    val visualMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        onImageSelected(uri)
    }

    val legacyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        onImageSelected(uri)
    }

    return remember(visualMediaLauncher, legacyLauncher) {
        GalleryPickerManager(
            launchVisualMediaPicker = {
                visualMediaLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            launchLegacyPicker = {
                legacyLauncher.launch("image/*")
            },
        )
    }
}
