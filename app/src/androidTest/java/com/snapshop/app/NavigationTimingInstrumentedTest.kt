package com.snapshop.app

import android.util.Log
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.snapshop.app.core.navigation.NavTimingBreakdown
import com.snapshop.app.core.navigation.NavTimingTracker
import com.snapshop.app.core.navigation.NAV_TIMING_TAG
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Measures navigation timing on a real device/emulator.
 * Results are logged under [NAV_TIMING_TAG] and asserted via [NavTimingTracker].
 */
@RunWith(AndroidJUnit4::class)
class NavigationTimingInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        NavTimingTracker.clear()
    }

    @Test
    fun measureBottomTabHomeToProfile() {
        waitForBottomNav()
        NavTimingTracker.clear()
        composeRule.onNodeWithTag("bottom_nav_profile").performClick()
        val breakdown = waitForBreakdown("Profile")
        logAndAssertReasonable(breakdown, maxClickToFrameMs = 5_000)
    }

    @Test
    fun measureBottomTabProfileToHome() {
        waitForBottomNav()
        composeRule.onNodeWithTag("bottom_nav_profile").performClick()
        waitForBreakdown("Profile")
        NavTimingTracker.clear()
        composeRule.onNodeWithTag("bottom_nav_home").performClick()
        val breakdown = waitForBreakdown("Home")
        logAndAssertReasonable(breakdown, maxClickToFrameMs = 5_000)
    }

    @Test
    fun measureBottomTabRecreationHomeProfileHome() {
        waitForBottomNav()
        val homeFirst = waitForCompositionInstance("Home")
        NavTimingTracker.clear()
        composeRule.onNodeWithTag("bottom_nav_profile").performClick()
        waitForBreakdown("Profile")
        val profileFirst = NavTimingTracker.getBreakdown("Profile")!!.compositionInstanceId
        NavTimingTracker.clear()
        composeRule.onNodeWithTag("bottom_nav_home").performClick()
        val homeSecondBreakdown = waitForBreakdown("Home")
        val homeSecond = homeSecondBreakdown.compositionInstanceId
        Log.i(
            NAV_TIMING_TAG,
            "TabRecreation: Home instance $homeFirst then $homeSecond (recreated=${homeFirst != homeSecond})",
        )
        assertTrue(
            "Home tab should be recreated on return (new composition instance expected)",
            homeFirst != homeSecond,
        )
    }

    @Test
    fun measureHomeToCameraAndBack() {
        waitForBottomNav()
        waitForHomeContent()
        NavTimingTracker.clear()
        composeRule.onNodeWithTag("home_take_photo_button").performClick()
        val cameraBreakdown = waitForBreakdown("Camera", timeoutMs = 5_000)
        logAndAssertReasonable(cameraBreakdown, maxClickToFrameMs = 5_000)
        NavTimingTracker.clear()
        composeRule.onNodeWithTag("camera_close_button").performClick()
        val homeBreakdown = waitForBreakdown("Home", timeoutMs = 5_000)
        logAndAssertReasonable(homeBreakdown, maxClickToFrameMs = 5_000)
    }

    private fun waitForBottomNav() {
        composeRule.waitUntil(25_000) {
            composeRule.onAllNodesWithTag("bottom_nav_home", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun waitForHomeContent() {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("home_screen", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun waitForCompositionInstance(route: String): Int {
        composeRule.waitUntil(10_000) {
            NavTimingTracker.getBreakdown(route)?.compositionInstanceId?.let { it > 0 } == true ||
                composeRule.onAllNodesWithTag(
                    when (route) {
                        "Home" -> "home_screen"
                        "Profile" -> "profile_screen_content"
                        else -> route
                    },
                    useUnmergedTree = true,
                ).fetchSemanticsNodes().isNotEmpty()
        }
        return NavTimingTracker.getBreakdown(route)?.compositionInstanceId ?: -1
    }

    private fun waitForBreakdown(route: String, timeoutMs: Long = 10_000): NavTimingBreakdown {
        composeRule.waitUntil(timeoutMs) {
            NavTimingTracker.hasBreakdownFor(route)
        }
        return requireNotNull(NavTimingTracker.getBreakdown(route))
    }

    private fun waitForMetrics(route: String, timeoutMs: Long = 10_000) {
        composeRule.waitUntil(timeoutMs) {
            NavTimingTracker.hasBreakdownFor(route) || NavTimingTracker.hasLayoutFor(route)
        }
    }

    private fun logAndAssertReasonable(
        breakdown: NavTimingBreakdown,
        maxClickToFrameMs: Long,
    ) {
        Log.i(NAV_TIMING_TAG, "TEST_RESULT ${breakdown.route}: $breakdown")
        Log.i(
            NAV_TIMING_TAG,
            "TEST_SUMMARY ${breakdown.route}: " +
                "click→dest=${breakdown.clickToDestinationMs}ms, " +
                "dest→compose=${breakdown.destinationToCompositionMs}ms, " +
                "compose→layout=${breakdown.compositionToLayoutMs ?: -1}ms, " +
                "compose→frame=${breakdown.compositionToFrameMs}ms, " +
                "click→frame=${breakdown.clickToFrameMs}ms",
        )
        assertNotNull(breakdown)
        // Log-only thresholds — fail only on extreme stalls (>5s) indicating a hang.
        assertTrue(
            "${breakdown.route} click→frame ${breakdown.clickToFrameMs}ms exceeds ${maxClickToFrameMs}ms",
            breakdown.clickToFrameMs <= maxClickToFrameMs,
        )
    }
}
