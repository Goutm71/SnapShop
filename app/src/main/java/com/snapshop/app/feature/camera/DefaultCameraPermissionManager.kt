package com.snapshop.app.feature.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultCameraPermissionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : CameraPermissionManager {

    override fun hasCameraPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

    override fun resolvePermissionStatus(
        isGranted: Boolean,
        shouldShowRationale: Boolean,
        hasRequestedBefore: Boolean,
    ): CameraPermissionStatus = when {
        isGranted -> CameraPermissionStatus.Granted
        shouldShowRationale -> CameraPermissionStatus.Denied
        hasRequestedBefore -> CameraPermissionStatus.PermanentlyDenied
        else -> CameraPermissionStatus.Denied
    }
}
