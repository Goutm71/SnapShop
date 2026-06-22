package com.snapshop.app.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import coil.size.Scale
import com.snapshop.app.core.navigation.LocalMainTabVisible

/** Caps decoded bitmap size so thumbnails do not load full camera-resolution URLs. */
enum class SnapImageDisplaySize(val maxDp: Dp) {
    /** Snaps grid cards (~175dp tall, half-column wide). */
    Thumbnail(200.dp),
    /** Profile / edit-profile avatars (80–100dp). */
    Avatar(120.dp),
    /** Snap detail hero image (~341dp tall). */
    Hero(400.dp),
}

@Composable
fun SnapAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    displaySize: SnapImageDisplaySize = SnapImageDisplaySize.Thumbnail,
) {
    val tabVisible = LocalMainTabVisible.current
    if (!tabVisible) {
        Box(modifier = modifier)
        return
    }

    val resolvedModel = resolveImageModel(model)
    if (resolvedModel == null) {
        Box(modifier = modifier)
        return
    }

    val context = LocalContext.current
    val density = LocalDensity.current
    val decodeSizePx = remember(displaySize, density) {
        with(density) { displaySize.maxDp.roundToPx().coerceAtLeast(1) }
    }

    var isLoading by remember(resolvedModel) { mutableStateOf(true) }

    val request = remember(resolvedModel, decodeSizePx, context) {
        ImageRequest.Builder(context)
            .data(resolvedModel)
            .crossfade(true)
            .size(decodeSizePx, decodeSizePx)
            .precision(Precision.INEXACT)
            .scale(Scale.FIT)
            .build()
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(),
            contentScale = contentScale,
            onLoading = { isLoading = true },
            onSuccess = { isLoading = false },
            onError = { isLoading = false },
        )
        if (isLoading) {
            SnapAsyncImagePlaceholder()
        }
    }
}

private fun resolveImageModel(model: Any?): Any? = when (model) {
    null -> null
    is String -> model.takeIf { it.isNotBlank() }
    else -> model
}

@Composable
private fun SnapAsyncImagePlaceholder(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.fillMaxSize(0.25f),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            strokeWidth = 2.dp,
        )
    }
}
