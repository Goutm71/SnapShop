package com.snapshop.app.feature.camera

enum class CameraPermissionStatus {
    Granted,
    Denied,
    PermanentlyDenied,
}

interface CameraPermissionManager {
    fun hasCameraPermission(): Boolean

    fun resolvePermissionStatus(
        isGranted: Boolean,
        shouldShowRationale: Boolean,
        hasRequestedBefore: Boolean,
    ): CameraPermissionStatus
}
