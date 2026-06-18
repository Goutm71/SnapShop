package com.snapshop.app.core.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController

inline fun <reified T : Any> NavDestination?.isRoute(): Boolean =
    this?.hasRoute(T::class) == true

/**
 * Bottom-nav tab switch. Pops to the nested [Main] graph start destination ([Home])
 * so sibling tab routes swap without extra graph-level work.
 *
 * Selection in the bottom bar must be derived from [NavHostController.currentBackStackEntry]
 * only — optimistic tab state causes the bar to update before NavHost content swaps.
 */
fun NavHostController.navigateTopLevel(route: Any) {
    if (isAtTopLevelTabRoot(route) && !hasOverlayAboveMain()) return

    navigate(route) {
        popUpTo<Home> {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavHostController.navigateAndClearBackStack(route: Any) {
    navigate(route) {
        popUpTo<Splash> {
            inclusive = true
        }
        launchSingleTop = true
    }
}

/**
 * Exits the current overlay instantly. Tab content in [MainTabHost] is already composed below.
 */
fun NavHostController.exitOverlay() {
    popBackStack()
}

/**
 * Closes overlay flow(s) and lands on Home. Pops first for instant reveal, then switches tab if needed.
 */
fun NavHostController.exitToHomeTab() {
    while (hasOverlayAboveMain()) {
        if (!popBackStack()) break
    }
    navigateTopLevel(Home)
}

/**
 * Exits overlay screens (search, subscription success, etc.) and lands on Home.
 */
fun NavHostController.navigateHomeFromOverlay() {
    exitToHomeTab()
}

/**
 * Leaves [SubscriptionSuccess] and returns to Home.
 */
fun NavHostController.navigateHomeFromSubscriptionSuccess() {
    exitToHomeTab()
}

private fun NavHostController.isAtTopLevelTabRoot(route: Any): Boolean {
    val destination = currentBackStackEntry?.destination ?: return false
    return when (route) {
        Home -> destination.hasRoute<Home>()
        Snaps -> destination.hasRoute<Snaps>()
        Profile -> destination.hasRoute<Profile>()
        else -> false
    }
}

private fun NavHostController.hasOverlayAboveMain(): Boolean {
    val destination = currentBackStackEntry?.destination ?: return false
    return destination.isFullscreenOverlay()
}

private fun NavDestination.isFullscreenOverlay(): Boolean =
    hasRoute<SubscriptionSuccess>() ||
        hasRoute<Subscription>() ||
        hasRoute<Searching>() ||
        hasRoute<SearchResult>() ||
        hasRoute<NoMatch>() ||
        hasRoute<Camera>() ||
        hasRoute<ConfirmPhoto>() ||
        hasRoute<SnapDetails>() ||
        hasRoute<EditProfile>() ||
        hasRoute<ChangePassword>() ||
        hasRoute<DeleteAccount>() ||
        hasRoute<PrivacyPolicy>()
