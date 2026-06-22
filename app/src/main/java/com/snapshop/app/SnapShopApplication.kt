package com.snapshop.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.snapshop.app.core.image.SnapImageDecodeTracker
import com.snapshop.app.core.network.TokenManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.runBlocking

@HiltAndroidApp
class SnapShopApplication : Application(), ImageLoaderFactory {

    @Inject
    lateinit var tokenManager: TokenManager

    private var hasHandledProcessLaunch = false

    override fun onCreate() {
        super.onCreate()
        runBlocking { tokenManager.initialize() }
    }

    /**
     * True only once per process start. Used to reset navigation on cold launch
     * while still allowing back-stack restore during configuration changes.
     */
    fun consumeFreshProcessLaunch(): Boolean {
        if (hasHandledProcessLaunch) return false
        hasHandledProcessLaunch = true
        return true
    }

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .crossfade(true)
        .eventListener(SnapImageDecodeTracker)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .diskCachePolicy(CachePolicy.ENABLED)
        .memoryCache {
            MemoryCache.Builder(this)
                .maxSizePercent(0.25)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(cacheDir.resolve("snap_image_cache"))
                .maxSizeBytes(50L * 1024 * 1024)
                .build()
        }
        .build()
}
