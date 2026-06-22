package com.snapshop.app.core.navigation

import android.util.Log
import com.snapshop.app.BuildConfig
import androidx.navigation.NavDestination

const val NAV_DEBUG_TAG = "SnapNav"

internal object NavDebugLogger {
    const val TAG = NAV_DEBUG_TAG

    fun destinationChanged(route: String?) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "DestinationChanged($route)")
    }

    fun screenEnter(route: String) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "ScreenEnter($route)")
    }

    fun screenDispose(route: String) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "ScreenDispose($route)")
    }

    fun navigationStart(action: String, target: String) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "navigationStart: $action -> $target")
    }

    fun navigationComplete(target: String) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "navigationComplete: $target")
    }
}

internal fun NavDestination?.routeLabel(): String {
    val route = this?.route ?: return "null"
    val head = route.substringBefore("/")
    return head.substringAfterLast('.').ifEmpty { head }
}
