package com.snapshop.app.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.navigation.NavBackStackEntry

/**
 * Instant tab switches — no slide/fade and no [SizeTransform] resize animation.
 * The default [SizeTransform] spring is a common cause of bottom-nav flicker.
 */
object TabNavDefaults {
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
