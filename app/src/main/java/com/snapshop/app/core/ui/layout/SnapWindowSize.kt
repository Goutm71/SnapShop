package com.snapshop.app.core.ui.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import com.snapshop.app.core.ui.theme.SnapSpacing

enum class SnapWidthClass {
    Compact,
    Medium,
    Expanded,
}

val LocalSnapWidthClass = compositionLocalOf { SnapWidthClass.Compact }

@Composable
fun ProvideSnapWindowSize(content: @Composable () -> Unit) {
    val widthClass = rememberSnapWidthClass()
    CompositionLocalProvider(LocalSnapWidthClass provides widthClass) {
        content()
    }
}

@Composable
fun rememberSnapWidthClass(): SnapWidthClass {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    return when {
        screenWidthDp < 600 -> SnapWidthClass.Compact
        screenWidthDp < 840 -> SnapWidthClass.Medium
        else -> SnapWidthClass.Expanded
    }
}

fun SnapWidthClass.isCompactWidth(): Boolean = this == SnapWidthClass.Compact

fun SnapWidthClass.isMediumOrExpandedWidth(): Boolean = !isCompactWidth()

@Composable
fun rememberSnapGridColumnCount(
    compact: Int = 2,
    medium: Int = 3,
    expanded: Int = 4,
): Int {
    return when (rememberSnapWidthClass()) {
        SnapWidthClass.Compact -> compact
        SnapWidthClass.Medium -> medium
        SnapWidthClass.Expanded -> expanded
    }
}

@Composable
fun rememberSnapGridMinCellWidth(): Dp = SnapSpacing.snapsGridMinCellWidth
