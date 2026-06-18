package com.snapshop.app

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
import com.snapshop.app.core.navigation.NavigationGraph
import com.snapshop.app.core.ui.theme.AppTheme
import com.snapshop.app.core.ui.theme.BaseWhiteArgb
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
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
        setContent {
            val isAuthenticated by mainViewModel.isAuthenticated.collectAsStateWithLifecycle()

            AppTheme {
                NavigationGraph(
                    isAuthenticated = isAuthenticated,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
