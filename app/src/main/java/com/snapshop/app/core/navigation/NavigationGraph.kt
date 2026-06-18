package com.snapshop.app.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.snapshop.app.core.ui.components.AppBottomNavBar
import com.snapshop.app.core.ui.insets.snapNavigationBarPadding
import com.snapshop.app.core.ui.theme.snapAppBackground
import com.snapshop.app.feature.camera.CameraScreen
import com.snapshop.app.feature.camera.confirm.ConfirmPhotoScreen
import com.snapshop.app.feature.login.LoginScreen
import com.snapshop.app.feature.profile.edit.EditProfileScreen
import com.snapshop.app.feature.auth.forgotpassword.forgotPasswordGraph
import com.snapshop.app.feature.registration.RegistrationScreen
import com.snapshop.app.feature.search.nomatch.NoMatchScreen
import com.snapshop.app.feature.search.processing.SearchingScreen
import com.snapshop.app.feature.search.result.SearchResultScreen
import com.snapshop.app.feature.snaps.detail.SnapDetailsScreen
import com.snapshop.app.feature.splash.SplashScreen
import com.snapshop.app.feature.subscription.SubscriptionScreen
import com.snapshop.app.feature.subscription.success.SubscriptionSuccessScreen
import com.snapshop.app.feature.profile.delete.DeleteAccountScreen
import com.snapshop.app.feature.profile.password.ChangePasswordScreen
import com.snapshop.app.feature.profile.privacy.PrivacyPolicyScreen
import com.snapshop.app.SnapShopApplication

@Composable
fun NavigationGraph(
    isAuthenticated: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val application = context.applicationContext as SnapShopApplication
    val isFreshProcessLaunch = remember { application.consumeFreshProcessLaunch() }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    LaunchedEffect(isFreshProcessLaunch) {
        if (isFreshProcessLaunch) {
            navController.navigateAndClearBackStack(Splash)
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
    val showMainTabHost = isAuthenticated &&
        currentDestination?.hierarchy?.any { it.hasRoute<Main>() } == true
    val selectedBottomNavItem = BottomNavItem.items.firstOrNull { it.isSelected(currentDestination) }
        ?: BottomNavItem.HomeTab

    val mainBackStackEntry = if (showMainTabHost) {
        remember(navController) { navController.getBackStackEntry<Main>() }
    } else {
        null
    }

    val onBottomNavItemSelected = remember(navController) {
        { item: BottomNavItem ->
            navController.navigateTopLevel(item.route)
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Splash,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = TabNavDefaults.enter,
                    exitTransition = TabNavDefaults.exit,
                    popEnterTransition = TabNavDefaults.popEnter,
                    popExitTransition = TabNavDefaults.popExit,
                    sizeTransform = TabNavDefaults.sizeTransform,
                ) {
                    authGraph(navController)
                    mainGraph(navController)
                }

                if (mainBackStackEntry != null && showBottomBar) {
                    MainTabHost(
                        mainEntry = mainBackStackEntry,
                        selectedTab = selectedBottomNavItem,
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1f),
                        onNavigateToCamera = {
                            navController.navigate(Camera) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToSubscription = {
                            navController.navigate(Subscription) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToSnapDetails = { snapId ->
                            navController.navigate(SnapDetails(snapId = snapId)) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToChangePassword = {
                            navController.navigate(ChangePassword) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToDeleteAccount = {
                            navController.navigate(DeleteAccount) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToPrivacyPolicy = {
                            navController.navigate(PrivacyPolicy) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToSubscriptionFromProfile = {
                            navController.navigate(Subscription) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToEditProfile = {
                            navController.navigate(EditProfile) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
            }
        }
    }
}

private fun androidx.navigation.NavGraphBuilder.authGraph(
    navController: androidx.navigation.NavHostController,
) {
    composable<Splash> {
        SplashScreen(
            onNavigateToHome = {
                navController.navigateAndClearBackStack(Home)
            },
            onNavigateToLogin = {
                navController.navigateAndClearBackStack(Login)
            },
        )
    }

    composable<Login> {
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

    composable<Register> {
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
                    popUpTo(Register) { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }

    forgotPasswordGraph(navController)
}

private fun androidx.navigation.NavGraphBuilder.mainGraph(
    navController: androidx.navigation.NavHostController,
) {
    navigation<Main>(
        startDestination = Home,
    ) {
        composable<Home> {
            TabNavPlaceholder()
        }

        composable<Snaps> {
            TabNavPlaceholder()
        }

        composable<Profile> {
            TabNavPlaceholder()
        }

        composable<EditProfile> {
            EditProfileScreen(
                onNavigateBack = { navController.exitOverlay() }
            )
        }

        composable<ChangePassword> {
            ChangePasswordScreen(
                onNavigateBack = { navController.exitOverlay() }
            )
        }

        composable<DeleteAccount> {
            DeleteAccountScreen(
                onNavigateBack = { navController.exitOverlay() },
                onNavigateToSplash = {
                    navController.navigate(Splash) {
                        popUpTo(Home) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<PrivacyPolicy> {
            PrivacyPolicyScreen(
                onNavigateBack = { navController.exitOverlay() }
            )
        }

        composable<Camera> {
            CameraScreen(
                onNavigateToSearchScope = { imageUri ->
                    navController.navigate(ConfirmPhoto(imageUri = imageUri)) {
                        popUpTo(Camera) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateBackHome = {
                    navController.popBackStack()
                },
            )
        }

        composable<ConfirmPhoto> {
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
                onNavigateToSearching = { imageUri, searchScope ->
                    navController.navigate(
                        Searching(
                            imageUri = imageUri,
                            searchScope = searchScope,
                        ),
                    ) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable<SnapDetails> {
            SnapDetailsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable<Searching> {
            SearchingScreen(
                onNavigateToSearchResult = { resultId ->
                    navController.navigate(SearchResult(resultId = resultId)) {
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
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }

        composable<SearchResult> {
            SearchResultScreen(
                onNavigateToHome = {
                    navController.exitToHomeTab()
                },
                onNavigateToCamera = {
                    navController.navigate(Camera) {
                        popUpTo<Home> { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable<NoMatch> {
            NoMatchScreen(
                onNavigateToCamera = {
                    navController.navigate(Camera) {
                        popUpTo(Home) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToHome = {
                    navController.exitToHomeTab()
                }
            )
        }

        composable<Subscription> {
            SubscriptionScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSuccess = {
                    navController.navigate(SubscriptionSuccess) {
                        popUpTo<Subscription> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<SubscriptionSuccess> {
            SubscriptionSuccessScreen(
                onNavigateToHome = {
                    navController.exitToHomeTab()
                },
            )
        }
    }
}

@Composable
private fun TabNavPlaceholder() {
    Box(modifier = Modifier.fillMaxSize())
}
