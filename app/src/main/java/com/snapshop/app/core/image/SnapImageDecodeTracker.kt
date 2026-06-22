package com.snapshop.app.core.image

import android.util.Log
import coil.EventListener
import coil.decode.DecodeResult
import coil.decode.Decoder
import coil.request.ErrorResult
import coil.request.ImageRequest
import coil.request.Options
import coil.request.SuccessResult
import com.snapshop.app.BuildConfig
import com.snapshop.app.core.navigation.NAV_TIMING_TAG

/**
 * DEBUG-only Coil listener for correlating JPEG decode cost with navigation.
 * Filter Logcat: SnapNavTiming ImageDecode*
 */
object SnapImageDecodeTracker : EventListener {

    private const val TAG = NAV_TIMING_TAG

    override fun decodeStart(request: ImageRequest, decoder: Decoder, options: Options) {
        if (!BuildConfig.DEBUG) return
        Log.d(
            TAG,
            "ImageDecodeStart(data=${request.data}, target=${options.size.width}x${options.size.height})",
        )
    }

    override fun decodeEnd(
        request: ImageRequest,
        decoder: Decoder,
        options: Options,
        result: DecodeResult?,
    ) {
        if (!BuildConfig.DEBUG) return
        val drawable = result?.drawable
        Log.d(
            TAG,
            "ImageDecodeEnd(data=${request.data}, decoded=${drawable?.intrinsicWidth}x" +
                "${drawable?.intrinsicHeight}, target=${options.size.width}x${options.size.height})",
        )
    }

    override fun onSuccess(request: ImageRequest, result: SuccessResult) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "ImageDrawReady(data=${request.data})")
    }

    override fun onError(request: ImageRequest, result: ErrorResult) {
        if (!BuildConfig.DEBUG) return
        Log.d(TAG, "ImageLoadError(data=${request.data}, error=${result.throwable.message})")
    }
}
