package com.snapshop.app.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import kotlinx.coroutines.yield
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.snapshop.app.SnapShopApplication
import com.snapshop.app.core.wear.WearPhoneAction
import com.snapshop.app.core.wear.WearPhoneNavigationCoordinator
import com.snapshop.app.core.ui.components.AppBottomNavBar
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.theme.snapAppBackground
import com.snapshop.app.feature.auth.forgotpassword.forgotPasswordGraph
import com.snapshop.app.feature.camera.CameraScreen
import com.snapshop.app.feature.camera.confirm.ConfirmPhotoScreen
import com.snapshop.app.feature.login.LoginScreen
import com.snapshop.app.feature.merchant.automation.MerchantAutomationScreen
import com.snapshop.app.feature.profile.delete.DeleteAccountScreen
import com.snapshop.app.feature.profile.edit.EditProfileScreen
import com.snapshop.app.feature.profile.password.ChangePasswordScreen
import com.snapshop.app.feature.profile.privacy.PrivacyPolicyScreen
import com.snapshop.app.feature.registration.RegistrationScreen
import com.snapshop.app.feature.search.nomatch.NoMatchScreen
import com.snapshop.app.feature.search.processing.SearchingScreen
import com.snapshop.app.feature.search.result.SearchResultScreen
import com.snapshop.app.feature.snaps.detail.SnapDetailsScreen
import com.snapshop.app.feature.splash.SplashScreen
import com.snapshop.app.feature.subscription.SubscriptionScreen
import com.snapshop.app.feature.subscription.success.SubscriptionSuccessScreen

@Composable
fun NavigationGraph(
    isAuthenticated: Boolean,
    wearPhoneNavigationCoordinator: WearPhoneNavigationCoordinator,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val application = context.applicationContext as SnapShopApplication
    val isFreshProcessLaunch = remember { application.consumeFreshProcessLaunch() }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    DisposableEffect(navController) {
        val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, destination, _ ->
            NavTimingTracker.destinationChanged(destination.routeLabel())
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    LaunchedEffect(isFreshProcessLaunch) {
        if (isFreshProcessLaunch) {
            navController.navigateAndClearBackStack(Splash)
        }
    }

    LaunchedEffect(navController, isAuthenticated) {
        wearPhoneNavigationCoordinator.pendingAction.collect { action ->
            if (action == null) return@collect
            if (isAuthenticated) {
                when (action) {
                    WearPhoneAction.OpenCamera -> {
                        navController.navigate(Camera) { launchSingleTop = true }
                    }
                    is WearPhoneAction.OpenSearchResult -> {
                        navController.navigate(SearchResult(resultId = action.resultId)) {
                            launchSingleTop = true
                        }
                    }
                    WearPhoneAction.OpenApp -> {
                        navController.navigateTopLevel(Home)
                    }
                }
            }
            wearPhoneNavigationCoordinator.consumeAction()
        }
    }

    LaunchedEffect(isAuthenticated, currentDestination) {
        if (!isAuthenticated) {
            val isAuthRoute = currentDestination?.hasRoute<Splash>() == true ||
                currentDestination?.hasRoute<Login>() == true ||
                currentDestination?.hasRoute<Register>() == true ||
                currentDestination?.hasRoute<OTPVerification>() == true ||
                currentDestination?.hasRoute<ForgotPassword>() == true ||
                currentDestination?.hasRoute<ResetPassword>() == true

            if (currentDestination != null && !isAuthRoute) {
                navController.navigate(Login) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val showBottomBar = isAuthenticated && currentDestination.showsBottomNav()
    val isOverlayOpen = currentDestination?.isFullscreenOverlay() == true
    val showMainTabHost = isAuthenticated &&
        currentDestination?.hierarchy?.any { it.hasRoute<Main>() } == true
    val tabFromDestination = BottomNavItem.items.firstOrNull { it.isSelected(currentDestination) }
    var lastTabKey by rememberSaveable { mutableStateOf(BottomNavItem.HomeTab.routeKey()) }
    LaunchedEffect(tabFromDestination) {
        if (tabFromDestination != null) {
            lastTabKey = tabFromDestination.routeKey()
        }
    }
    val selectedBottomNavItem = tabFromDestination
        ?: bottomNavItemFromKey(lastTabKey)
        ?: BottomNavItem.HomeTab
    val mainTabHostSelectedTab = tabFromDestination
        ?: bottomNavItemFromKey(lastTabKey)
        ?: BottomNavItem.HomeTab

    val mainBackStackEntry = if (showMainTabHost) {
        runCatching { navController.getBackStackEntry<Main>() }.getOrNull()
    } else {
        null
    }
    val keepMainTabHost = mainBackStackEntry != null && showMainTabHost

    var suppressHiddenTabKeepAlive by remember { mutableStateOf(false) }
    var resumeMainTabHostAfterOverlay by remember { mutableStateOf(true) }
    LaunchedEffect(isOverlayOpen) {
        if (isOverlayOpen) {
            suppressHiddenTabKeepAlive = true
            resumeMainTabHostAfterOverlay = false
        } else {
            // Let CameraX / overlay surfaces finish closing before restoring tab content.
            repeat(4) { withFrameNanos { } }
            delay(150)
            resumeMainTabHostAfterOverlay = true
            yield()
            withFrameNanos { }
            suppressHiddenTabKeepAlive = false
        }
    }
    val onBottomNavItemSelected = remember(navController) {
        { item: BottomNavItem ->
            navController.navigateTopLevel(item.route)
        }
    }

    val navHostContent: @Composable (Modifier) -> Unit = { contentModifier ->
        Box(modifier = contentModifier) {
            NavHost(
                navController = navController,
                startDestination = Splash,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(if (isOverlayOpen) 2f else 0f),
                enterTransition = TabNavDefaults.enter,
                exitTransition = TabNavDefaults.exit,
                popEnterTransition = TabNavDefaults.popEnter,
                popExitTransition = TabNavDefaults.popExit,
                sizeTransform = TabNavDefaults.sizeTransform,
            ) {
                composable<Splash> {
                    NavScreenLifecycle(screenName = "Splash") {
                        SplashScreen(
                            onNavigateToHome = {
                                navController.navigateAndClearBackStack(Home)
                            },
                            onNavigateToLogin = {
                                navController.navigateAndClearBackStack(Login)
                            },
                        )
                    }
                }

                composable<Login> {
                    NavScreenLifecycle(screenName = "Login") {
                        LoginScreen(
                            onNavigateToHome = {
                                navController.navigateAndClearBackStack(Home)
                            },
                            onNavigateToForgotPassword = {
                                navController.navigate(ForgotPassword)
                            },
                            onNavigateToRegister = {
                                navController.navigate(Register)
                            },
                        )
                    }
                }

                composable<Register> {
                    NavScreenLifecycle(screenName = "Register") {
                        RegistrationScreen(
                            onNavigateToLogin = {
                                navController.navigate(Login) {
                                    popUpTo(Register) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onNavigateToOtpVerification = { email, mobileNumber ->
                                navController.navigate(
                                    OTPVerification(
                                        email = email,
                                        mobileNumber = mobileNumber,
                                        flow = OtpVerificationFlow.Registration,
                                    ),
                                ) {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                }

                forgotPasswordGraph(navController)

                navigation<Main>(startDestination = Home) {
                    mainTabRoutes()
                    mainOverlayRoutes(navController)
                }
            }

            if (keepMainTabHost && !isOverlayOpen && resumeMainTabHostAfterOverlay) {
                MainTabHost(
                    mainEntry = mainBackStackEntry,
                    selectedTab = mainTabHostSelectedTab,
                    keepHiddenTabsAlive = showBottomBar && !suppressHiddenTabKeepAlive,
                    drawTabs = showBottomBar,
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(1f),
                    onNavigateToCamera = {
                        navController.navigate(Camera) { launchSingleTop = true }
                    },
                    onNavigateToConfirmPhoto = { imageUri ->
                        navController.navigate(ConfirmPhoto(imageUri = imageUri)) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToSubscription = {
                        navController.navigate(Subscription) { launchSingleTop = true }
                    },
                    onNavigateToSnapDetails = { snapId ->
                        NavTimingTracker.navigationClick("SnapsScreen", "SnapDetails($snapId)")
                        navController.navigate(SnapDetails(snapId = snapId)) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToChangePassword = {
                        navController.navigateProfileOverlay(ChangePassword, "ProfileScreen")
                    },
                    onNavigateToDeleteAccount = {
                        navController.navigateProfileOverlay(DeleteAccount, "ProfileScreen")
                    },
                    onNavigateToPrivacyPolicy = {
                        navController.navigateProfileOverlay(PrivacyPolicy, "ProfileScreen")
                    },
                    onNavigateToSubscriptionFromProfile = {
                        navController.navigate(Subscription) { launchSingleTop = true }
                    },
                    onNavigateToEditProfile = {
                        navController.navigateProfileOverlay(EditProfile, "ProfileScreen")
                    },
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .snapAppBackground(),
    ) {
        androidx.compose.material3.Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("navigation_graph"),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showBottomBar) {
                    AppBottomNavBar(
                        items = BottomNavItem.items,
                        selectedItem = selectedBottomNavItem,
                        onItemSelected = onBottomNavItemSelected,
                        modifier = Modifier.snapNavigationBarPadding(),
                    )
                }
            },
        ) { innerPadding ->
            navHostContent(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        }
    }
}

private fun NavGraphBuilder.mainTabRoutes() {
    composable<Home> { TabNavPlaceholder() }
    composable<Snaps> { TabNavPlaceholder() }
    composable<Profile> { TabNavPlaceholder() }
}

private fun NavGraphBuilder.mainOverlayRoutes(navController: NavHostController) {
    instantComposable<EditProfile> {
        NavScreenLifecycle(screenName = "EditProfile") {
            EditProfileScreen(onNavigateBack = { navController.exitOverlay() })
        }
    }

    instantComposable<ChangePassword> {
        NavScreenLifecycle(screenName = "ChangePassword") {
            ChangePasswordScreen(onNavigateBack = { navController.exitOverlay() })
        }
    }

    instantComposable<DeleteAccount> {
        NavScreenLifecycle(screenName = "DeleteAccount") {
            DeleteAccountScreen(
                onNavigateBack = { navController.exitOverlay() },
                onNavigateToSplash = {
                    navController.navigate(Splash) {
                        popUpTo(Home) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }

    instantComposable<PrivacyPolicy> {
        NavScreenLifecycle(screenName = "PrivacyPolicy") {
            PrivacyPolicyScreen(onNavigateBack = { navController.exitOverlay() })
        }
    }

    instantComposable<Camera> {
        NavScreenLifecycle(screenName = "Camera") {
            CameraScreen(
                onNavigateToSearchScope = { imageUri ->
                    navController.navigate(ConfirmPhoto(imageUri = imageUri)) {
                        popUpTo(Camera) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateBackHome = {
                    NavTimingTracker.navigationClick("CameraScreen", "popBackStack→Home")
                    navController.popBackStack()
                },
            )
        }
    }

    instantComposable<ConfirmPhoto> {
        NavScreenLifecycle(screenName = "ConfirmPhoto") {
            ConfirmPhotoScreen(
                onNavigateBackToCamera = {
                    navController.navigate(Camera) {
                        popUpTo<ConfirmPhoto> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateRetakeToCamera = {
                    navController.navigate(Camera) {
                        popUpTo<ConfirmPhoto> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToSearching = { imageUri ->
                    navController.navigate(
                        Searching(
                            imageUri = imageUri,
                        ),
                    ) {
                        launchSingleTop = true
                    }
                },
            )
        }
    }

    instantComposable<SnapDetails> {
        NavScreenLifecycle(screenName = "SnapDetails") {
            SnapDetailsScreen(
                onNavigateBack = { navController.exitOverlay() },
                onNavigateToMerchantAutomation = { merchantUrl, merchantName, resultId ->
                    navController.navigate(
                        MerchantAutomation(
                            merchantUrl = merchantUrl,
                            merchantName = merchantName,
                            resultId = resultId,
                        ),
                    ) {
                        launchSingleTop = true
                    }
                },
            )
        }
    }

    instantComposable<Searching> {
        NavScreenLifecycle(screenName = "Searching") {
            SearchingScreen(
                onNavigateToSearchResult = { resultId ->
                    navController.navigate(SearchResult(resultId = resultId)) {
                        popUpTo<Searching> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToMerchantAutomation = { merchantUrl, merchantName, resultId ->
                    navController.navigate(
                        MerchantAutomation(
                            merchantUrl = merchantUrl,
                            merchantName = merchantName,
                            resultId = resultId,
                        ),
                    ) {
                        popUpTo<Searching> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToNoMatch = {
                    navController.navigate(NoMatch) {
                        popUpTo<Searching> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }

    instantComposable<SearchResult> {
        NavScreenLifecycle(screenName = "SearchResult") {
            SearchResultScreen(
                onNavigateToHome = { navController.exitToHomeTab() },
                onNavigateToCamera = {
                    navController.navigate(Camera) {
                        popUpTo<Home> { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToMerchantAutomation = { merchantUrl, merchantName, resultId ->
                    navController.navigate(
                        MerchantAutomation(
                            merchantUrl = merchantUrl,
                            merchantName = merchantName,
                            resultId = resultId,
                        ),
                    ) {
                        launchSingleTop = true
                    }
                },
            )
        }
    }

    instantComposable<MerchantAutomation> {
        NavScreenLifecycle(screenName = "MerchantAutomation") {
            MerchantAutomationScreen(onNavigateBack = { navController.popBackStack() })
        }
    }

    instantComposable<NoMatch> {
        NavScreenLifecycle(screenName = "NoMatch") {
            NoMatchScreen(
                onNavigateToCamera = {
                    navController.navigate(Camera) {
                        popUpTo(Home) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToHome = { navController.exitToHomeTab() },
            )
        }
    }

    instantComposable<Subscription> {
        NavScreenLifecycle(screenName = "Subscription") {
            SubscriptionScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSuccess = {
                    navController.navigate(SubscriptionSuccess) {
                        popUpTo<Subscription> { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }

    instantComposable<SubscriptionSuccess> {
        NavScreenLifecycle(screenName = "SubscriptionSuccess") {
            SubscriptionSuccessScreen(
                onNavigateToHome = { navController.navigateHomeFromSubscriptionSuccess() },
            )
        }
    }
}

private inline fun <reified T : Any> NavGraphBuilder.instantComposable(
    noinline content: @Composable () -> Unit,
) {
    composable<T>(
        enterTransition = OverlayNavDefaults.enter,
        exitTransition = OverlayNavDefaults.exit,
        popEnterTransition = OverlayNavDefaults.popEnter,
        popExitTransition = OverlayNavDefaults.popExit,
        sizeTransform = OverlayNavDefaults.sizeTransform,
        content = { content() },
    )
}

@Composable
private fun TabNavPlaceholder() {
    Box(modifier = Modifier.fillMaxSize())
}
