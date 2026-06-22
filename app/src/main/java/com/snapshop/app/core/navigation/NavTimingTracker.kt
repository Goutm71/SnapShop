package com.snapshop.app.core.navigation

import android.os.SystemClock
import android.util.Log
import com.snapshop.app.BuildConfig
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

const val NAV_TIMING_TAG = "SnapNavTiming"

data class NavTimingBreakdown(
    val route: String,
    val navigationClickMs: Long,
    val destinationChangedMs: Long,
    val firstCompositionMs: Long,
    val firstLayoutMs: Long?,
    val firstFrameDrawnMs: Long,
    val viewModelInitMs: Long?,
    val clickToDestinationMs: Long,
    val destinationToCompositionMs: Long,
    val compositionToLayoutMs: Long?,
    val layoutToFrameMs: Long?,
    val compositionToFrameMs: Long,
    val clickToFrameMs: Long,
    val compositionInstanceId: Int,
    val repositoryCalls: List<String>,
) {
    override fun toString(): String =
        buildString {
            appendLine("NavTiming/$route")
            appendLine("  navigationClick          t=0ms")
            appendLine("  destinationChanged       +${clickToDestinationMs}ms")
            appendLine("  firstComposition         +${destinationToCompositionMs}ms (from dest) / +${firstCompositionMs - navigationClickMs}ms (from click)")
            firstLayoutMs?.let { layoutMs ->
                val fromCompose = layoutMs - firstCompositionMs
                appendLine("  firstLayout              +${fromCompose}ms (from compose) / +${layoutMs - navigationClickMs}ms (from click)")
            }
            appendLine("  firstFrameDrawn          +${compositionToFrameMs}ms (from compose) / +${clickToFrameMs}ms (from click)")
            layoutToFrameMs?.let { appendLine("  layoutToFrame            +${it}ms") }
            viewModelInitMs?.let { appendLine("  viewModelInit            +${it - navigationClickMs}ms (from click)") }
            appendLine("  compositionInstanceId    $compositionInstanceId")
            if (repositoryCalls.isNotEmpty()) {
                appendLine("  repositoryCalls          ${repositoryCalls.joinToString()}")
            }
        }
}

/**
 * DEBUG-only navigation timing probe.
 * Correlates: navigation click → destination changed → first composition → first frame drawn.
 */
object NavTimingTracker {
    private val enabled get() = BuildConfig.DEBUG

    private var navigationClickMs: Long = 0L
    private var navigationClickTarget: String? = null
    private var navigationClickSource: String? = null

    private val destinationChangedMs = ConcurrentHashMap<String, Long>()
    private val firstCompositionMs = ConcurrentHashMap<String, Long>()
    private val firstLayoutMs = ConcurrentHashMap<String, Long>()
    private val firstFrameDrawnMs = ConcurrentHashMap<String, Long>()
    private val viewModelInitMs = ConcurrentHashMap<String, Long>()
    private val compositionInstanceIds = ConcurrentHashMap<String, Int>()
    private val repositoryCalls = ConcurrentHashMap<String, MutableList<String>>()
    private val breakdowns = ConcurrentHashMap<String, NavTimingBreakdown>()

    private val instanceCounter = AtomicInteger(0)

    fun clear() {
        if (!enabled) return
        navigationClickMs = 0L
        navigationClickTarget = null
        navigationClickSource = null
        destinationChangedMs.clear()
        firstCompositionMs.clear()
        firstLayoutMs.clear()
        firstFrameDrawnMs.clear()
        viewModelInitMs.clear()
        compositionInstanceIds.clear()
        repositoryCalls.clear()
        breakdowns.clear()
    }

    fun navigationClick(source: String, target: String) {
        if (!enabled) return
        navigationClickMs = SystemClock.elapsedRealtime()
        navigationClickTarget = target
        navigationClickSource = source
        Log.d(NAV_TIMING_TAG, "NavigationClick(source=$source, target=$target, t=0ms)")
    }

    fun destinationChanged(route: String) {
        if (!enabled) return
        val now = SystemClock.elapsedRealtime()
        destinationChangedMs[route] = now
        val fromClick = if (navigationClickMs > 0L) now - navigationClickMs else -1L
        Log.d(NAV_TIMING_TAG, "DestinationChanged($route) +${fromClick}ms from click")
        NavDebugLogger.destinationChanged(route)
    }

    fun firstComposition(route: String, instanceId: Int) {
        if (!enabled) return
        if (firstCompositionMs.containsKey(route)) return
        val now = SystemClock.elapsedRealtime()
        firstCompositionMs[route] = now
        compositionInstanceIds[route] = instanceId
        val destMs = destinationChangedMs[route]
        val fromDest = if (destMs != null) now - destMs else -1L
        val fromClick = if (navigationClickMs > 0L) now - navigationClickMs else -1L
        Log.d(
            NAV_TIMING_TAG,
            "FirstComposition($route) instance=$instanceId +${fromDest}ms from dest, +${fromClick}ms from click",
        )
        NavDebugLogger.screenEnter(route)
    }

    fun firstLayout(route: String) {
        if (!enabled) return
        if (firstLayoutMs.containsKey(route)) return
        val now = SystemClock.elapsedRealtime()
        firstLayoutMs[route] = now
        val composeMs = firstCompositionMs[route]
        val fromCompose = if (composeMs != null) now - composeMs else -1L
        val fromClick = if (navigationClickMs > 0L) now - navigationClickMs else -1L
        Log.d(
            NAV_TIMING_TAG,
            "FirstLayout($route) +${fromCompose}ms from compose, +${fromClick}ms from click",
        )
    }

    fun firstFrameDrawn(route: String) {
        if (!enabled) return
        if (firstFrameDrawnMs.containsKey(route)) return
        val now = SystemClock.elapsedRealtime()
        firstFrameDrawnMs[route] = now
        val composeMs = firstCompositionMs[route]
        val fromCompose = if (composeMs != null) now - composeMs else -1L
        val fromClick = if (navigationClickMs > 0L) now - navigationClickMs else -1L
        Log.d(
            NAV_TIMING_TAG,
            "FirstFrameDrawn($route) +${fromCompose}ms from compose, +${fromClick}ms from click",
        )
        publishBreakdown(route)
    }

    fun screenDispose(route: String, instanceId: Int) {
        if (!enabled) return
        Log.d(NAV_TIMING_TAG, "ScreenDispose($route) instance=$instanceId")
        NavDebugLogger.screenDispose(route)
    }

    fun viewModelInit(route: String) {
        if (!enabled) return
        if (viewModelInitMs.containsKey(route)) return
        val now = SystemClock.elapsedRealtime()
        viewModelInitMs[route] = now
        val fromClick = if (navigationClickMs > 0L) now - navigationClickMs else -1L
        Log.d(NAV_TIMING_TAG, "ViewModelInit($route) +${fromClick}ms from click")
    }

    fun repositoryCallStart(route: String, call: String) {
        if (!enabled) return
        val now = SystemClock.elapsedRealtime()
        val fromClick = if (navigationClickMs > 0L) now - navigationClickMs else -1L
        repositoryCalls.computeIfAbsent(route) { mutableListOf() }
            .add("$call start +${fromClick}ms")
        Log.d(NAV_TIMING_TAG, "RepositoryCallStart($route, $call) +${fromClick}ms from click")
    }

    fun repositoryCallEnd(route: String, call: String, outcome: String) {
        if (!enabled) return
        val now = SystemClock.elapsedRealtime()
        val fromClick = if (navigationClickMs > 0L) now - navigationClickMs else -1L
        repositoryCalls.computeIfAbsent(route) { mutableListOf() }
            .add("$call $outcome +${fromClick}ms")
        Log.d(NAV_TIMING_TAG, "RepositoryCallEnd($route, $call, $outcome) +${fromClick}ms from click")
    }

    fun nextCompositionInstanceId(): Int = instanceCounter.incrementAndGet()

    fun hasBreakdownFor(route: String): Boolean = breakdowns.containsKey(route)

    fun hasLayoutFor(route: String): Boolean = firstLayoutMs.containsKey(route)

    fun getBreakdown(route: String): NavTimingBreakdown? = breakdowns[route]

    fun allBreakdowns(): List<NavTimingBreakdown> = breakdowns.values.toList()

    private fun publishBreakdown(route: String) {
        val clickMs = navigationClickMs.takeIf { it > 0L } ?: return
        val destMs = destinationChangedMs[route] ?: return
        val composeMs = firstCompositionMs[route] ?: return
        val frameMs = firstFrameDrawnMs[route] ?: return

        val breakdown = NavTimingBreakdown(
            route = route,
            navigationClickMs = clickMs,
            destinationChangedMs = destMs,
            firstCompositionMs = composeMs,
            firstLayoutMs = firstLayoutMs[route],
            firstFrameDrawnMs = frameMs,
            viewModelInitMs = viewModelInitMs[route],
            clickToDestinationMs = destMs - clickMs,
            destinationToCompositionMs = composeMs - destMs,
            compositionToLayoutMs = firstLayoutMs[route]?.let { it - composeMs },
            layoutToFrameMs = firstLayoutMs[route]?.let { frameMs - it },
            compositionToFrameMs = frameMs - composeMs,
            clickToFrameMs = frameMs - clickMs,
            compositionInstanceId = compositionInstanceIds[route] ?: -1,
            repositoryCalls = repositoryCalls[route]?.toList().orEmpty(),
        )
        breakdowns[route] = breakdown
        Log.i(NAV_TIMING_TAG, breakdown.toString())
    }
}
