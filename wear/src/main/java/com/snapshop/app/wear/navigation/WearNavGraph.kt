package com.snapshop.app.wear.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.snapshop.app.wear.data.WearDataLayerRepository
import com.snapshop.app.wear.feature.details.SearchDetailsScreen
import com.snapshop.app.wear.feature.home.HomeScreen
import com.snapshop.app.wear.feature.recent.RecentSearchesScreen
import com.snapshop.app.wear.phone.PhoneActionLauncher

private const val ROUTE_HOME = "home"
private const val ROUTE_RECENT = "recent"
private const val ROUTE_DETAILS = "details/{searchId}/{title}/{timestamp}"

@Composable
fun WearNavGraph() {
    val context = LocalContext.current
    val dataLayerRepository = remember { WearDataLayerRepository(context) }
    val phoneActionLauncher = remember { PhoneActionLauncher(context) }
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = ROUTE_HOME,
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                phoneActionLauncher = phoneActionLauncher,
                onNavigateToRecentSearches = {
                    navController.navigate(ROUTE_RECENT)
                },
            )
        }
        composable(ROUTE_RECENT) {
            RecentSearchesScreen(
                dataLayerRepository = dataLayerRepository,
                onNavigateToDetails = { searchId, title, timestamp ->
                    val encodedTitle = title.replace("/", " ")
                    navController.navigate("details/$searchId/$encodedTitle/$timestamp")
                },
            )
        }
        composable(ROUTE_DETAILS) { backStackEntry ->
            val searchId = backStackEntry.arguments?.getString("searchId").orEmpty()
            val title = backStackEntry.arguments?.getString("title").orEmpty()
            val timestamp = backStackEntry.arguments?.getString("timestamp")?.toLongOrNull() ?: 0L
            SearchDetailsScreen(
                searchId = searchId,
                title = title,
                timestamp = timestamp,
                phoneActionLauncher = phoneActionLauncher,
            )
        }
    }
}
