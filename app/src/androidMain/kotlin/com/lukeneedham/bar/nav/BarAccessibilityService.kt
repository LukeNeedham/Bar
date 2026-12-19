package com.lukeneedham.bar.nav

import android.accessibilityservice.AccessibilityService
import android.app.ActivityOptions
import android.content.Intent
import android.net.Uri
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
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import android.widget.FrameLayout
import com.lukeneedham.bar.nicknames.NicknameRepository
import com.lukeneedham.bar.voice.VoiceSession
import com.lukeneedham.bar.voice.platform.BikeNotificationListener
import com.lukeneedham.bar.voice.platform.MicPermissionActivity
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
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
    private val nicknameRepository: NicknameRepository by inject()
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var voiceStateJob: Job? = null
    private var callJob: Job? = null

    private val handler = Handler(Looper.getMainLooper())
    private var navBar: NavBarView? = null
    private var barParams: WindowManager.LayoutParams? = null
    private var searchRoot: FrameLayout? = null
    private var searchPanel: SearchPanelView? = null
    private var editorRoot: FrameLayout? = null
    private var editorPanel: NicknameEditorView? = null
    private var keyboardSeen = false
    private var appSearch: AppSearch? = null
    private var recentApps: List<RecentApps.App> = emptyList()
    private var nicknames: Map<String, String> = emptyMap()
    private val edgeViews = mutableListOf<EdgeSwipeView>()
    private var refreshQueued = false

    private val forceStopper = ForceStopper(this)
    private var menuView: android.view.View? = null
    private val lockScreen = LockScreenWatcher(this) { isLocked -> applyVisibility(isLocked) }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val navMode = Settings.Secure.getInt(contentResolver, "navigation_mode", -1)
        Logger.i(
            "service connected sdk=${Build.VERSION.SDK_INT} device=${Build.MANUFACTURER} ${Build.MODEL} " +
                "navigationMode=$navMode (0=3-button 1=2-button 2=gesture)",
        )
        nicknameRepository.nicknames
            .onEach {
                nicknames = it
                searchPanel?.let { panel -> showMatches(panel.query()) }
            }
            .launchIn(uiScope)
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
            onCloseSearch = ::closeSearch
            onTaskSwitcher = { performGlobalAction(GLOBAL_ACTION_RECENTS) }
            onPreviousApp = { recentApps.firstOrNull()?.let(::openApp) }
            onApp = ::openApp
            onResult = { app ->
                closeSearch()
                openApp(app)
            }
            onMic = ::onMic
            onMenu = ::openMenu
            onAppMenu = ::openAppMenu
            onCall = ::returnToCall
        }
        val params = overlayParams(WindowManager.LayoutParams.MATCH_PARENT, height).apply { gravity = Gravity.BOTTOM }
        wm.addView(bar, params)
        barParams = params
        navBar = bar
        voiceStateJob?.cancel()
        voiceStateJob = voice.state.onEach { bar.setVoiceState(it) }.launchIn(uiScope)
        callJob?.cancel()
        callJob = BikeNotificationListener.call.onEach { bar.setCallOngoing(it != null) }.launchIn(uiScope)
        addEdgeSwipes(wm, height)
        applyVisibility(lockScreen.isLocked)
        Logger.i("navigation bar added, height=${height}px")
        refreshApps()
    }

    private fun removeViews(wm: WindowManager) {
        closeMenu()
        closeNicknameEditor()
        closeSearch()
        voiceStateJob?.cancel()
        callJob?.cancel()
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
        val screenHeight = screenHeight(wm)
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

    private fun screenHeight(wm: WindowManager) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        wm.maximumWindowMetrics.bounds.height()
    } else {
        @Suppress("DEPRECATION")
        DisplayMetrics().also { wm.defaultDisplay.getRealMetrics(it) }.heightPixels
    }

    /** The bar and its edge swipes are hidden on the lock screen, where the system's own navigation bar is not the bar's to replace. */
    private fun applyVisibility(isLocked: Boolean) {
        if (isLocked) {
            closeMenu()
            closeNicknameEditor()
            closeSearch()
        }
        val visibility = if (isLocked) View.GONE else View.VISIBLE
        navBar?.visibility = visibility
        edgeViews.forEach { it.visibility = visibility }
    }

    /** Brings the call back on screen in the app handling it, by what that app's call notification does when tapped. */
    private fun returnToCall() {
        val call = BikeNotificationListener.call.value
        Logger.i("call button tapped, call=${call?.packageName}", tag = "Call")
        if (call == null) return
        // Android 14 stops a PendingIntent sender starting an activity from the background unless the sender opts in.
        val options = if (Build.VERSION.SDK_INT >= 34) {
            ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                .toBundle()
        } else {
            null
        }
        runCatching { call.open.send(this, 0, null, null, null, null, options) }
            .onSuccess { Logger.i("call intent sent", tag = "Call") }
            .onFailure {
                Logger.e("could not send the call intent, opening the app instead", it)
                packageManager.getLaunchIntentForPackage(call.packageName)
                    ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ?.let { launch -> runCatching { startActivity(launch) } }
            }
    }

    /** Shows the long press menu of the circle in a window over the screen above the bar, so the bar stays tappable. */
    private fun openMenu() {
        if (menuView != null) return
        val wm = getSystemService(WindowManager::class.java)
        val barHeight = barParams?.height ?: return
        val menu = CircleMenuView(this).apply {
            onClose = ::closeMenu
            onSpeak = {
                closeMenu()
                onMic()
            }
            onTasks = {
                closeMenu()
                performGlobalAction(GLOBAL_ACTION_RECENTS)
            }
        }
        val params = overlayParams(WindowManager.LayoutParams.MATCH_PARENT, screenHeight(wm) - barHeight).apply {
            gravity = Gravity.TOP
        }
        wm.addView(menu, params)
        menuView = menu
    }

    /** Shows the options of [app], a long press on its icon, in a window above the bar lined up with the icon at [iconLeft]. */
    private fun openAppMenu(app: RecentApps.App, iconLeft: Int) {
        closeMenu()
        val wm = getSystemService(WindowManager::class.java)
        val barHeight = barParams?.height ?: return
        val menu = AppMenuView(this, app.label, iconLeft).apply {
            onClose = ::closeMenu
            onOpen = {
                closeMenu()
                openApp(app)
            }
            onAppInfo = {
                closeMenu()
                runCatching {
                    startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app.packageName, null))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }.onFailure { Logger.w("could not open app info of ${app.packageName}", it) }
            }
            onNicknames = {
                closeMenu()
                openNicknameEditor(app)
            }
            onForceStop = {
                closeMenu()
                forceStopper.forceStop(app.packageName)
            }
            onUninstall = {
                closeMenu()
                runCatching {
                    startActivity(
                        Intent(Intent.ACTION_DELETE, Uri.fromParts("package", app.packageName, null))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }.onFailure { Logger.w("could not uninstall ${app.packageName}", it) }
            }
        }
        val params = overlayParams(WindowManager.LayoutParams.MATCH_PARENT, screenHeight(wm) - barHeight).apply {
            gravity = Gravity.TOP
        }
        wm.addView(menu, params)
        menuView = menu
    }

    private fun closeMenu() {
        val menu = menuView ?: return
        menuView = null
        getSystemService(WindowManager::class.java).removeView(menu)
    }

    /** The microphone is only asked for here, at the first tap: until then the bar needs no more permissions than it did. */
    private fun onMic() {
        if (MicPermissionActivity.hasMicPermission(this)) voice.onMicTap() else MicPermissionActivity.launch(this)
    }

    /**
     * Swaps the bar for the search above the keyboard, which needs a window that can take focus. The window covers the whole
     * screen, so a tap above the panel closes the search. The keyboard is drawn over accessibility overlays and reports no
     * height to them, so the panel is lifted to the top of the keyboard's window, found among the service's windows.
     */
    private fun openSearch() {
        if (searchPanel != null) return
        val wm = getSystemService(WindowManager::class.java)
        val panel = SearchPanelView(this)
        val root = FrameLayout(this).apply { setOnClickListener { closeSearch() } }
        root.addView(
            panel,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM),
        )
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
        }
        panel.onQuery = ::showMatches
        panel.onOpen = { app ->
            closeSearch()
            openApp(app)
        }
        panel.onClose = ::closeSearch
        showMatches("")
        keyboardSeen = false
        wm.addView(root, params)
        searchRoot = root
        searchPanel = panel
        // The keyboard is drawn just above the window that asked for it, so the bar, which shows the matches under the keys,
        // goes on again after the search window to stay above the keyboard.
        navBar?.let { bar ->
            wm.removeView(bar)
            wm.addView(bar, barParams)
        }
        panel.focusField()
        // If the keyboard never shows up among the windows, guess its height rather than leave the panel under it.
        handler.postDelayed({ if (searchPanel === panel && !keyboardSeen) liftPanel(dpToPx(guessKeyboardDp)) }, keyboardWaitMs)
        Thread {
            if (appSearch == null) appSearch = AppSearch.load(this)
            handler.post { if (searchPanel === panel) showMatches(panel.query()) }
        }.start()
    }

    /** The editor of the nicknames of [app] above the keyboard, in a window like the search's, which a tap above it closes. */
    private fun openNicknameEditor(app: RecentApps.App) {
        if (editorPanel != null || searchPanel != null) return
        val wm = getSystemService(WindowManager::class.java)
        val panel = NicknameEditorView(this, app.label, nicknames[app.packageName].orEmpty())
        val root = FrameLayout(this).apply { setOnClickListener { closeNicknameEditor() } }
        root.addView(
            panel,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM),
        )
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
        }
        panel.onClose = ::closeNicknameEditor
        panel.onSave = { text ->
            closeNicknameEditor()
            uiScope.launch { nicknameRepository.set(app.packageName, text) }
        }
        keyboardSeen = false
        wm.addView(root, params)
        editorRoot = root
        editorPanel = panel
        panel.focusField()
        handler.postDelayed({ if (editorPanel === panel && !keyboardSeen) liftPanel(dpToPx(guessKeyboardDp)) }, keyboardWaitMs)
    }

    private fun closeNicknameEditor() {
        val root = editorRoot ?: return
        editorRoot = null
        editorPanel = null
        getSystemService(WindowManager::class.java).removeView(root)
    }

    /** Shows the apps that match [query] along the bar: the recents, in order, while nothing is typed. */
    private fun showMatches(query: String) {
        val typed = query.isNotBlank()
        val apps = if (typed) appSearch?.find(query, nicknames).orEmpty() else recentApps
        searchPanel?.firstMatch = if (typed) apps.firstOrNull() else null
        navBar?.showResults(apps, markFirst = typed)
    }

    /** Moves the panel to sit on the keyboard, and closes the search once the keyboard has gone (Back hides it). */
    private fun updateKeyboard() {
        if (searchPanel == null && editorPanel == null) return
        val keyboard = windows.firstOrNull { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }
        if (keyboard == null) {
            if (keyboardSeen) {
                closeSearch()
                closeNicknameEditor()
            }
            return
        }
        keyboardSeen = true
        val bounds = Rect()
        keyboard.getBoundsInScreen(bounds)
        liftPanel(screenHeight(getSystemService(WindowManager::class.java)) - bounds.top)
    }

    private fun liftPanel(bottom: Int) {
        val panel: android.view.View = searchPanel ?: editorPanel ?: return
        val layout = panel.layoutParams as FrameLayout.LayoutParams
        if (layout.bottomMargin == bottom) return
        layout.bottomMargin = bottom
        panel.layoutParams = layout
    }

    private fun closeSearch() {
        closeMenu()
        val root = searchRoot ?: return
        searchRoot = null
        searchPanel = null
        getSystemService(WindowManager::class.java).removeView(root)
        navBar?.hideResults()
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
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) updateKeyboard()
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            updateKeyboard()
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
        /** How many recent apps are kept: the bar shows the first [recentsMax], the search the rest too. */
        const val appsMax = 12
        const val keyboardWaitMs = 1500L
        const val guessKeyboardDp = 300
    }
}
