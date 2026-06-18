package com.snapshop.app.core.ui.theme

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

/**
 * App shell background matching Figma/CSS:
 * `linear-gradient(180deg, #FFF7F6 0%, #FFF5FF 100%), #FFF`
 */
val SnapAppGradientBrush: Brush
    @Composable get() = Brush.verticalGradient(
        colors = listOf(SnapGradientStart, SnapGradientEnd),
    )

/** Full-bleed app gradient background (white base + gradient overlay). */
@Composable
fun Modifier.snapAppBackground(): Modifier = this
    .background(SnapBackgroundFallback)
    .background(SnapAppGradientBrush)
