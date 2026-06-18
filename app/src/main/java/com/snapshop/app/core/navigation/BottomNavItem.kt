package com.snapshop.app.core.navigation

import androidx.annotation.DrawableRes
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.snapshop.app.R

sealed class BottomNavItem(
    val route: Any,
    val label: String,
    @DrawableRes val iconRes: Int,
    @DrawableRes val selectedIconRes: Int = iconRes,
    val testTag: String,
) {
    data object HomeTab : BottomNavItem(
        route = Home,
        label = "Home",
        iconRes = R.drawable.ic_nav_home,
        testTag = "bottom_nav_home",
    )

    data object SnapTab : BottomNavItem(
        route = Snaps,
        label = "Snap",
        iconRes = R.drawable.ic_nav_snap,
        testTag = "bottom_nav_snap",
    )

    data object ProfileTab : BottomNavItem(
        route = Profile,
        label = "Profile",
        iconRes = R.drawable.ic_nav_profile,
        testTag = "bottom_nav_profile",
    )

    companion object {
        val items: List<BottomNavItem> = listOf(HomeTab, SnapTab, ProfileTab)
    }
}

fun BottomNavItem.isSelected(currentDestination: NavDestination?): Boolean =
    currentDestination?.hierarchy?.any { destination ->
        when (this) {
            is BottomNavItem.HomeTab -> destination.hasRoute<Home>()
            is BottomNavItem.SnapTab -> destination.hasRoute<Snaps>()
            is BottomNavItem.ProfileTab -> destination.hasRoute<Profile>()
        }
    } == true

fun BottomNavItem.routeKey(): String = when (this) {
    is BottomNavItem.HomeTab -> "home"
    is BottomNavItem.SnapTab -> "snaps"
    is BottomNavItem.ProfileTab -> "profile"
}

fun bottomNavItemFromKey(key: String?): BottomNavItem? = when (key) {
    "home" -> BottomNavItem.HomeTab
    "snaps" -> BottomNavItem.SnapTab
    "profile" -> BottomNavItem.ProfileTab
    else -> null
}

fun NavDestination?.showsBottomNav(): Boolean =
    BottomNavItem.items.any { it.isSelected(this) }
