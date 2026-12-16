package com.lukeneedham.bar.nav

import android.accessibilityservice.AccessibilityService
import android.content.Intent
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
import com.lukeneedham.bar.voice.VoiceSession
import com.lukeneedham.bar.voice.platform.MicPermissionActivity
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Covers the system's 3-button navigation bar with a [NavBarView] of the mic, recent apps and search, and puts a thin [EdgeSwipeView]
 * down each side edge whose inward swipe goes Back. All of it only in portrait, only with 3-button navigation, and not on the
 * lock screen. A mic button on the bar runs one voice command at a time. The search button swaps the bar for a
 * [SearchPanelView] above the system keyboard, to open any installed app by name.
 */
class BarAccessibilityService : AccessibilityService(), KoinComponent {

    private val voice: VoiceSession by inject()
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var voiceStateJob: Job? = null

    private val handler = Handler(Looper.getMainLooper())
    private var navBar: NavBarView? = null
    private var searchPanel: SearchPanelView? = null
    private var appSearch: AppSearch? = null
    private var recentApps: List<RecentApps.App> = emptyList()
    private val edgeViews = mutableListOf<EdgeSwipeView>()
    private var refreshQueued = false

    private val lockScreen = LockScreenWatcher(this) { isLocked -> applyVisibility(isLocked) }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val navMode = Settings.Secure.getInt(contentResolver, "navigation_mode", -1)
        Logger.i(
            "service connected sdk=${Build.VERSION.SDK_INT} device=${Build.MANUFACTURER} ${Build.MODEL} " +
                "navigationMode=$navMode (0=3-button 1=2-button 2=gesture)",
        )
        lockScreen.start()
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
        val height = if (id != 0) resources.getDimensionPixelSize(id) else dpToPx(defaultBarDp)
        val bar = NavBarView(this).apply {
            onSearch = ::openSearch
            onApp = ::openApp
            onMic = ::onMic
        }
        wm.addView(bar, overlayParams(WindowManager.LayoutParams.MATCH_PARENT, height).apply { gravity = Gravity.BOTTOM })
        navBar = bar
        voiceStateJob?.cancel()
        voiceStateJob = voice.state.onEach { bar.setVoiceState(it) }.launchIn(uiScope)
        addEdgeSwipes(wm, height)
        applyVisibility(lockScreen.isLocked)
        Logger.i("navigation bar added, height=${height}px")
        refreshApps()
    }

    private fun removeViews(wm: WindowManager) {
        closeSearch()
        voiceStateJob?.cancel()
        voice.cancel()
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
            val params = overlayParams(dpToPx(EdgeSwipeView.widthDp), screenHeight - barHeight).apply {
                gravity = Gravity.TOP or (if (fromRight) Gravity.RIGHT else Gravity.LEFT)
            }
            wm.addView(view, params)
            edgeViews.add(view)
        }
    }

    /** The bar and its edge swipes are hidden on the lock screen, where the system's own navigation bar is not the bar's to replace. */
    private fun applyVisibility(isLocked: Boolean) {
        if (isLocked) closeSearch()
        val visibility = if (isLocked) View.GONE else View.VISIBLE
        navBar?.visibility = visibility
        edgeViews.forEach { it.visibility = visibility }
    }

    /** The microphone is only asked for here, at the first tap: until then the bar needs no more permissions than it did. */
    private fun onMic() {
        if (MicPermissionActivity.hasMicPermission(this)) voice.onMicTap() else MicPermissionActivity.launch(this)
    }

    /** Swaps the bar for the search above the keyboard, which needs a window that can take focus. */
    private fun openSearch() {
        if (searchPanel != null) return
        val wm = getSystemService(WindowManager::class.java)
        val panel = SearchPanelView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
        }
        // The keyboard is drawn under accessibility overlays, so the panel lifts itself above it.
        panel.onKeyboardHeight = { keyboard ->
            if (params.y != keyboard && searchPanel === panel) {
                params.y = keyboard
                wm.updateViewLayout(panel, params)
            }
        }
        panel.onQuery = { query -> panel.setResults(appSearch?.find(query).orEmpty().take(searchMax), typed = query.isNotBlank()) }
        panel.onOpen = { app ->
            closeSearch()
            openApp(app)
        }
        panel.onClose = ::closeSearch
        panel.setResults(recentApps.take(recentsMax), typed = false)
        wm.addView(panel, params)
        searchPanel = panel
        navBar?.visibility = View.GONE
        panel.focusField()
        Thread {
            if (appSearch == null) appSearch = AppSearch.load(this)
            handler.post { if (searchPanel === panel) panel.onQuery?.invoke(panel.query()) }
        }.start()
    }

    private fun closeSearch() {
        val panel = searchPanel ?: return
        searchPanel = null
        getSystemService(WindowManager::class.java).removeView(panel)
        navBar?.visibility = if (lockScreen.isLocked) View.GONE else View.VISIBLE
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
        }, refreshMs)
    }

    private fun refreshApps() {
        if (navBar == null) return
        Thread {
            val recents = try {
                RecentApps.load(this, appsMax)
            } catch (e: RuntimeException) {
                Logger.w("could not load recent apps", e)
                return@Thread
            }
            handler.post {
                recentApps = recents.others
                navBar?.setApps(recents.others.take(recentsMax))
            }
        }.start()
    }

    private fun dpToPx(dp: Int) = (dp * resources.displayMetrics.density).toInt()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Something new came to the front: the apps on the bar are out of date, and the lock screen may have come or gone.
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            lockScreen.checkSoon()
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
        lockScreen.stop()
        removeViews(getSystemService(WindowManager::class.java))
        uiScope.cancel()
        return super.onUnbind(intent)
    }

    private companion object {
        /** Set between connecting and unbinding, so a configuration change before or after does not touch the windows. */
        @Volatile
        var isConnected = false

        const val defaultBarDp = 48
        const val refreshMs = 400L
        /** Only the three most recent apps other than the one on screen are on the bar. */
        const val recentsMax = 3
        const val appsMax = recentsMax
        const val searchMax = 12
    }
}
