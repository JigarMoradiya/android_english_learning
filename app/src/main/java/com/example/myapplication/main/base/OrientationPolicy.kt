package com.example.myapplication.main.base

import android.content.pm.ActivityInfo
import androidx.compose.runtime.mutableStateListOf
import com.example.myapplication.main.base.nav.RouteNavigation

/**
 * Which screens may rotate to portrait.
 *
 * The app was built landscape-only, so a screen is added to [portraitReady] only once it has a
 * portrait layout. Every other screen keeps the landscape lock it always had, so nothing that
 * has not been converted can appear sideways. The activity handles configuration changes itself
 * (see the manifest), so rotating never recreates it and a running activity keeps its state.
 */
object OrientationPolicy {

    private val portraitReady: Set<String> = setOf(
        RouteNavigation.AgeCategories.route,
    )

    /**
     * True while a sheet or dialog that is still landscape-only is open on top of a portrait-ready
     * screen (paywall, daily limit, parental gate...). Removed screen by screen as they are converted.
     */
    private val overlayHolders = mutableStateListOf<String>()
    val landscapeOnlyOverlayOpen: Boolean get() = overlayHolders.isNotEmpty()

    fun holdLandscape(tag: String) { if (tag !in overlayHolders) overlayHolders.add(tag) }
    fun releaseLandscape(tag: String) { overlayHolders.remove(tag) }

    fun requestedOrientation(route: String?): Int {
        val canRotate = route != null && route in portraitReady && !landscapeOnlyOverlayOpen
        return if (canRotate) ActivityInfo.SCREEN_ORIENTATION_USER else ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
    }
}
