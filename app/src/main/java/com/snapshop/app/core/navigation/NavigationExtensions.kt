package com.snapshop.app.core.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController

inline fun <reified T : Any> NavDestination?.isRoute(): Boolean =
    this?.hasRoute(T::class) == true

/**
 * Bottom-nav tab switch. Pops to the nested [Main] graph start destination ([Home])
 * so sibling tab routes swap with [saveState] / [restoreState].
 *
 * Selection in the bottom bar must be derived from [NavHostController.currentBackStackEntry]
 * only — optimistic tab state causes the bar to update before NavHost content swaps.
 */
fun NavHostController.navigateTopLevel(route: Any) {
    if (isAtTopLevelTabRoot(route) && !hasOverlayAboveMain()) return

    NavTimingTracker.navigationClick("navigateTopLevel", route.toString())
    NavDebugLogger.navigationStart("navigateTopLevel", route.toString())
    navigate(route) {
        popUpTo<Home> {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
    NavDebugLogger.navigationComplete(route.toString())
}

fun NavHostController.navigateAndClearBackStack(route: Any) {
    NavDebugLogger.navigationStart("navigateAndClearBackStack", route.toString())
    navigate(route) {
        popUpTo(graph.id) {
            inclusive = true
        }
        launchSingleTop = true
    }
    NavDebugLogger.navigationComplete(route.toString())
}

/** Opens a profile/settings overlay and records navigation timing. */
fun NavHostController.navigateProfileOverlay(route: Any, source: String) {
    NavTimingTracker.navigationClick(source, route.toString())
    NavDebugLogger.navigationStart("navigateProfileOverlay", route.toString())
    navigate(route) { launchSingleTop = true }
    NavDebugLogger.navigationComplete(route.toString())
}

/** Pops the current overlay screen off the back stack. */
fun NavHostController.exitOverlay() {
    val route = currentBackStackEntry?.destination?.routeLabel() ?: "unknown"
    NavTimingTracker.navigationClick("exitOverlay", "popBackStack(from=$route)")
    NavDebugLogger.navigationStart("exitOverlay", "popBackStack")
    popBackStack()
    NavDebugLogger.navigationComplete("popBackStack")
}

/**
 * Returns to [Home] in one navigation transaction, clearing every overlay above it.
 */
fun NavHostController.exitToHomeTab() {
    NavDebugLogger.navigationStart("exitToHomeTab", Home.toString())
    navigate(Home) {
        popUpTo<Home> {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
    NavDebugLogger.navigationComplete(Home.toString())
}

/** @see exitToHomeTab */
fun NavHostController.navigateHomeFromOverlay() = exitToHomeTab()

/**
 * Leaves [SubscriptionSuccess] without saving its back-stack state so tab switches
 * (e.g. Profile) do not restore the success overlay.
 */
fun NavHostController.navigateHomeFromSubscriptionSuccess() {
    NavDebugLogger.navigationStart("navigateHomeFromSubscriptionSuccess", Home.toString())
    navigate(Home) {
        popUpTo<Home> {
            saveState = false
        }
        launchSingleTop = true
        restoreState = true
    }
    NavDebugLogger.navigationComplete(Home.toString())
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

fun NavDestination.isFullscreenOverlay(): Boolean =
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
        hasRoute<PrivacyPolicy>() ||
        hasRoute<MerchantAutomation>()

/** Profile settings sub-screens opened from the Profile tab (not camera/search flows). */
fun NavDestination?.isProfileFlowOverlay(): Boolean =
    this?.let { destination ->
        destination.hasRoute<EditProfile>() ||
            destination.hasRoute<ChangePassword>() ||
            destination.hasRoute<DeleteAccount>() ||
            destination.hasRoute<PrivacyPolicy>()
    } == true
