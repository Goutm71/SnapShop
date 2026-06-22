package com.snapshop.app.core.navigation

import androidx.compose.runtime.compositionLocalOf

/**
 * When false, tab content is composed but not visible on screen — image loaders must skip work.
 * Tied to [drawVisible] (selected tab + bottom bar showing), not selection alone, so overlays
 * like Snap Details do not trigger Snaps grid loads underneath.
 * Defaults to true outside [MainTabHost].
 */
val LocalMainTabVisible = compositionLocalOf { true }
