package com.snapshop.app

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snapshop.app.core.common.AppConstants
import com.snapshop.app.core.navigation.NavigationGraph
import com.snapshop.app.core.ui.layout.ProvideSnapWindowSize
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhiteArgb
import com.snapshop.app.core.wear.WearPhoneNavigationCoordinator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    @Inject lateinit var wearPhoneNavigationCoordinator: WearPhoneNavigationCoordinator

    override fun onCreate(savedInstanceState: Bundle?) {
        applyOrientationPolicy()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                BaseWhiteArgb,
                BaseWhiteArgb,
            ),
        )
        super.onCreate(savedInstanceState)
        wearPhoneNavigationCoordinator.handleIntent(intent)
        setContent {
            val isAuthenticated by mainViewModel.isAuthenticated.collectAsStateWithLifecycle()

            AppTheme {
                ProvideSnapWindowSize {
                    NavigationGraph(
                        isAuthenticated = isAuthenticated,
                        wearPhoneNavigationCoordinator = wearPhoneNavigationCoordinator,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    private fun applyOrientationPolicy() {
        requestedOrientation = if (isTabletDevice()) {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    private fun isTabletDevice(): Boolean =
        resources.configuration.smallestScreenWidthDp >= AppConstants.TABLET_SMALLEST_WIDTH_DP

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        wearPhoneNavigationCoordinator.handleIntent(intent)
    }
}
