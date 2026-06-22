package com.snapshop.app.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.navigation.NavBackStackEntry

/**
 * Per-destination instant transitions for overlay routes inside the nested [Main] graph.
 * NavHost wraps destinations in [androidx.compose.animation.AnimatedContent]; without
 * explicit zero-duration popExit, the outgoing screen stays composed and drawn on top
 * for at least one frame after [androidx.navigation.NavController.popBackStack].
 */
object OverlayNavDefaults {
    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
        { EnterTransition.None }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
        { ExitTransition.None }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
        { EnterTransition.None }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
        { ExitTransition.None }

    val sizeTransform: AnimatedContentTransitionScope<NavBackStackEntry>.() -> SizeTransform? =
        { null }
}
