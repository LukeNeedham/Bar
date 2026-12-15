package com.lukeneedham.bar.nav

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.lukeneedham.common.logger.Logger

/**
 * Covers the system's 3-button navigation bar with a [NavBarView] of recent apps and Home, and puts a thin [EdgeSwipeView]
 * down each side edge whose inward swipe goes Back. All of it only in portrait, only with 3-button navigation, and not on the
 * lock screen.
 */
class BarAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var navBar: NavBarView? = null
    private val edgeViews = mutableListOf<EdgeSwipeView>()
    private var refreshQueued = false
    private var screenReceiverRegistered = false

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = updateVisibility()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val navMode = Settings.Secure.getInt(contentResolver, "navigation_mode", -1)
        Logger.i(
            "service connected sdk=${Build.VERSION.SDK_INT} device=${Build.MANUFACTURER} ${Build.MODEL} " +
                "navigationMode=$navMode (0=3-button 1=2-button 2=gesture)",
        )
        val screenEvents = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, screenEvents, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(screenReceiver, screenEvents)
        }
        screenReceiverRegistered = true
        isConnected = true
        sync()
    }

    /** Whether the bar can stand in for the navigation bar: 3-button navigation, held upright. */
    private fun isWanted(): Boolean {
        val navMode = Settings.Secure.getInt(contentResolver, "navigation_mode", -1)
        val upright = resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        // -1: the setting does not exist (before Android 10), where navigation is always by buttons.
        return upright && (navMode == 0 || navMode == -1)
    }

    /** Adds or removes the bar and the edge swipes to match [isWanted]. */
    private fun sync() {
        val wm = getSystemService(WindowManager::class.java)
        if (!isWanted()) {
            removeViews(wm)
            return
        }
        if (navBar != null) return
        val id = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        val height = if (id != 0) resources.getDimensionPixelSize(id) else dpToPx(DEFAULT_BAR_DP)
        val bar = NavBarView(this).apply {
            onHome = { performGlobalAction(GLOBAL_ACTION_HOME) }
            onTaskSwitcher = { performGlobalAction(GLOBAL_ACTION_RECENTS) }
            onApp = ::openApp
        }
        wm.addView(bar, overlayParams(WindowManager.LayoutParams.MATCH_PARENT, height).apply { gravity = Gravity.BOTTOM })
        navBar = bar
        addEdgeSwipes(wm, height)
        updateVisibility()
        Logger.i("navigation bar added, height=${height}px")
        refreshApps()
    }

    private fun removeViews(wm: WindowManager) {
        navBar?.let { wm.removeView(it) }
        navBar = null
        edgeViews.forEach { wm.removeView(it) }
        edgeViews.clear()
    }

    private fun overlayParams(width: Int, height: Int) = WindowManager.LayoutParams(
        width,
        height,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    )

    /** Strips down both side edges, above the bar, whose inward swipe goes Back, as the system's gesture would. */
    private fun addEdgeSwipes(wm: WindowManager, barHeight: Int) {
        val screenHeight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            wm.maximumWindowMetrics.bounds.height()
        } else {
            @Suppress("DEPRECATION")
            DisplayMetrics().also { wm.defaultDisplay.getRealMetrics(it) }.heightPixels
        }
        listOf(false, true).forEach { fromRight ->
            val view = EdgeSwipeView(this, fromRight).apply {
                onSwipe = { performGlobalAction(GLOBAL_ACTION_BACK) }
            }
            val params = overlayParams(dpToPx(EdgeSwipeView.WIDTH_DP), screenHeight - barHeight).apply {
                gravity = Gravity.TOP or (if (fromRight) Gravity.RIGHT else Gravity.LEFT)
            }
            wm.addView(view, params)
            edgeViews.add(view)
        }
    }

    /** The bar and its edge swipes are hidden on the lock screen, where the system's own navigation bar is not the bar's to replace. */
    private fun updateVisibility() {
        val locked = getSystemService(KeyguardManager::class.java).isKeyguardLocked
        val visibility = if (locked) View.GONE else View.VISIBLE
        navBar?.visibility = visibility
        edgeViews.forEach { it.visibility = visibility }
    }

    private fun openApp(app: RecentApps.App) {
        try {
            RecentApps.launch(this, app)
            Logger.i("switching to ${app.packageName}")
        } catch (e: RuntimeException) {
            Logger.w("could not switch to ${app.packageName}", e)
        }
    }

    /** Reloads the apps on the bar a moment after the last change on screen. */
    private fun scheduleRefresh() {
        if (navBar == null || refreshQueued) return
        refreshQueued = true
        handler.postDelayed({
            refreshQueued = false
            refreshApps()
        }, REFRESH_MS)
    }

    private fun refreshApps() {
        if (navBar == null) return
        Thread {
            val recents = try {
                RecentApps.load(this, APPS_MAX)
            } catch (e: RuntimeException) {
                Logger.w("could not load recent apps", e)
                return@Thread
            }
            val apps = listOfNotNull(recents.current) + recents.others
            handler.post { navBar?.setApps(apps, recents.current?.packageName) }
        }.start()
    }

    private fun dpToPx(dp: Int) = (dp * resources.displayMetrics.density).toInt()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Something new came to the front: the apps on the bar are out of date, and the lock screen may have come or gone.
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            updateVisibility()
            // The keyguard's state can lag behind the window that announces it.
            handler.postDelayed(::updateVisibility, KEYGUARD_RECHECK_MS)
            scheduleRefresh()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (isConnected) sync()
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        Logger.i("service unbound")
        isConnected = false
        if (screenReceiverRegistered) unregisterReceiver(screenReceiver)
        screenReceiverRegistered = false
        removeViews(getSystemService(WindowManager::class.java))
        return super.onUnbind(intent)
    }

    private companion object {
        /** Set between connecting and unbinding, so a configuration change before or after does not touch the windows. */
        @Volatile
        var isConnected = false

        const val DEFAULT_BAR_DP = 48
        const val REFRESH_MS = 400L
        const val KEYGUARD_RECHECK_MS = 300L
        const val APPS_MAX = 12
    }
}
