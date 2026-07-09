package com.snapshop.app.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import com.snapshop.app.feature.home.HomeScreen
import com.snapshop.app.feature.home.HomeViewModel
import com.snapshop.app.feature.profile.ProfileScreen
import com.snapshop.app.feature.profile.ProfileViewModel
import com.snapshop.app.feature.snaps.SnapsScreen
import com.snapshop.app.feature.snaps.SnapsViewModel

/**
 * Bottom-nav tabs rendered outside [NavHost]'s [androidx.compose.animation.AnimatedContent]
 * cycle so tab switches are instant (visibility toggle only, no dispose/recreate).
 */
@Composable
fun MainTabHost(
    mainEntry: NavBackStackEntry,
    selectedTab: BottomNavItem,
    onNavigateToCamera: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToSnapDetails: (String) -> Unit,
    onNavigateToConfirmPhoto: (String) -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToDeleteAccount: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onNavigateToSubscriptionFromProfile: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
    /** When false (overlay open), only the selected tab is composed to avoid background image work. */
    keepHiddenTabsAlive: Boolean = true,
    /** When false, tab panes stay composed but are not drawn (overlay covers them). */
    drawTabs: Boolean = true,
) {
    var visitedTabKeys by rememberSaveable {
        mutableStateOf(setOf(BottomNavItem.HomeTab.routeKey()))
    }

    LaunchedEffect(selectedTab) {
        visitedTabKeys = visitedTabKeys + selectedTab.routeKey()
    }

    val homeViewModel = hiltViewModel<HomeViewModel>(mainEntry)
    val snapsViewModel = hiltViewModel<SnapsViewModel>(mainEntry)
    val profileViewModel = hiltViewModel<ProfileViewModel>(mainEntry)

    Box(modifier = modifier.fillMaxSize()) {
        val homeSelected = selectedTab is BottomNavItem.HomeTab
        if (shouldComposeTab(homeSelected, BottomNavItem.HomeTab.routeKey(), visitedTabKeys, keepHiddenTabsAlive)) {
            MainTabPane(
                isSelected = homeSelected,
                drawTabs = drawTabs,
                testTag = "main_tab_pane_home",
            ) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToCamera = onNavigateToCamera,
                    onNavigateToSubscription = onNavigateToSubscription,
                    onNavigateToConfirmPhoto = onNavigateToConfirmPhoto,
                )
            }
        }

        val snapsSelected = selectedTab is BottomNavItem.SnapTab
        if (shouldComposeTab(snapsSelected, BottomNavItem.SnapTab.routeKey(), visitedTabKeys, keepHiddenTabsAlive)) {
            MainTabPane(
                isSelected = snapsSelected,
                drawTabs = drawTabs,
                testTag = "main_tab_pane_snaps",
            ) {
                SnapsScreen(
                    viewModel = snapsViewModel,
                    onNavigateToSnapDetails = onNavigateToSnapDetails,
                )
            }
        }

        val profileSelected = selectedTab is BottomNavItem.ProfileTab
        if (shouldComposeTab(profileSelected, BottomNavItem.ProfileTab.routeKey(), visitedTabKeys, keepHiddenTabsAlive)) {
            MainTabPane(
                isSelected = profileSelected,
                drawTabs = drawTabs,
                testTag = "main_tab_pane_profile",
            ) {
                ProfileScreen(
                    viewModel = profileViewModel,
                    onNavigateToChangePassword = onNavigateToChangePassword,
                    onNavigateToDeleteAccount = onNavigateToDeleteAccount,
                    onNavigateToPrivacyPolicy = onNavigateToPrivacyPolicy,
                    onNavigateToSubscription = onNavigateToSubscriptionFromProfile,
                    onNavigateToEditProfile = onNavigateToEditProfile,
                )
            }
        }
    }
}

/** Selected tab always composes; other visited tabs compose only while bottom nav is visible. */
private fun shouldComposeTab(
    isSelected: Boolean,
    tabKey: String,
    visitedTabKeys: Set<String>,
    keepHiddenTabsAlive: Boolean,
): Boolean = isSelected || (keepHiddenTabsAlive && tabKey in visitedTabKeys)

@Composable
private fun MainTabPane(
    isSelected: Boolean,
    drawTabs: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val drawVisible = isSelected && drawTabs
    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(if (drawVisible) 1f else 0f)
            .drawWithContent {
                if (drawVisible) drawContent()
            }
            .testTag(testTag),
    ) {
        CompositionLocalProvider(LocalMainTabVisible provides drawVisible) {
            content()
        }
    }
}
