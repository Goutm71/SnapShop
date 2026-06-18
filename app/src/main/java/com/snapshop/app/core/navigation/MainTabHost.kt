package com.snapshop.app.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
 * Renders bottom-nav tabs outside [NavHost]'s dispose cycle.
 *
 * [NavHost] removes tab composables on every route change, which forces a full
 * recomposition flicker even when ViewModels retain data. This host keeps each
 * visited tab in composition and only toggles draw order — no teardown.
 */
@Composable
fun MainTabHost(
    mainEntry: NavBackStackEntry,
    selectedTab: BottomNavItem,
    onNavigateToCamera: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToSnapDetails: (String) -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToDeleteAccount: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onNavigateToSubscriptionFromProfile: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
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
        if (BottomNavItem.HomeTab.routeKey() in visitedTabKeys) {
            MainTabPane(
                visible = selectedTab is BottomNavItem.HomeTab,
                testTag = "main_tab_pane_home",
            ) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToCamera = onNavigateToCamera,
                    onNavigateToSubscription = onNavigateToSubscription,
                )
            }
        }

        if (BottomNavItem.SnapTab.routeKey() in visitedTabKeys) {
            MainTabPane(
                visible = selectedTab is BottomNavItem.SnapTab,
                testTag = "main_tab_pane_snaps",
            ) {
                SnapsScreen(
                    viewModel = snapsViewModel,
                    onNavigateToSnapDetails = onNavigateToSnapDetails,
                )
            }
        }

        if (BottomNavItem.ProfileTab.routeKey() in visitedTabKeys) {
            MainTabPane(
                visible = selectedTab is BottomNavItem.ProfileTab,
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

@Composable
private fun MainTabPane(
    visible: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(if (visible) 1f else 0f)
            .drawWithContent {
                if (visible) drawContent()
            }
            .testTag(testTag),
    ) {
        content()
    }
}
