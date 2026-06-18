package com.snapshop.app.core.ui.insets

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Modifier

fun Modifier.snapStatusBarPadding(): Modifier = statusBarsPadding()

fun Modifier.snapNavigationBarPadding(): Modifier = navigationBarsPadding()

/** Use with TopAppBar when the parent already applies [snapStatusBarPadding]. */
val SnapTopAppBarWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0)
