package com.snapshop.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import android.view.Choreographer

/**
 * Logs composition enter/dispose and first-frame draw for navigation timing probes.
 */
@Composable
fun NavScreenLifecycle(
    screenName: String,
    content: @Composable () -> Unit,
) {
    val instanceId = remember(screenName) { NavTimingTracker.nextCompositionInstanceId() }

    DisposableEffect(screenName, instanceId) {
        NavTimingTracker.firstComposition(screenName, instanceId)
        onDispose {
            NavTimingTracker.screenDispose(screenName, instanceId)
        }
    }

    content()
}

/**
 * Reports first layout and first draw for [route].
 * Layout can occur while NavHost still displays the outgoing destination on top.
 */
fun Modifier.navFirstFrame(route: String): Modifier = composed {
    var frameLogged by remember(route) { mutableStateOf(false) }
    var layoutLogged by remember(route) { mutableStateOf(false) }
    val view = LocalView.current

    DisposableEffect(route, view) {
        val choreographer = Choreographer.getInstance()
        val frameCallback = Choreographer.FrameCallback {
            if (!frameLogged) {
                frameLogged = true
                NavTimingTracker.firstFrameDrawn(route)
            }
        }
        view.post { choreographer.postFrameCallback(frameCallback) }
        onDispose {
            choreographer.removeFrameCallback(frameCallback)
        }
    }

    this
        .onGloballyPositioned {
            if (!layoutLogged) {
                layoutLogged = true
                NavTimingTracker.firstLayout(route)
            }
        }
        .drawWithContent {
            if (!frameLogged) {
                frameLogged = true
                NavTimingTracker.firstFrameDrawn(route)
            }
            drawContent()
        }
}
