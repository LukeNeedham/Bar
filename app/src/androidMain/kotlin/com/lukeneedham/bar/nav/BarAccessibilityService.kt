package com.lukeneedham.bar.nav

import android.accessibilityservice.AccessibilityService
import android.app.ActivityOptions
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Choreographer
import android.view.Gravity
import android.view.View
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import com.lukeneedham.bar.MainActivity
import com.lukeneedham.bar.R
import com.lukeneedham.bar.apps.HiddenAppsRepository
import com.lukeneedham.bar.nicknames.NicknameRepository
import com.lukeneedham.bar.voice.VoiceSession
import com.lukeneedham.bar.voice.VoiceSessionState
import com.lukeneedham.bar.voice.bike.CaptionBoard
import com.lukeneedham.bar.voice.dictation.DictationEvent
import com.lukeneedham.bar.voice.dictation.DictationPhase
import com.lukeneedham.bar.voice.dictation.DictationSession
import com.lukeneedham.bar.voice.platform.AccessibilityFieldInserter
import com.lukeneedham.bar.voice.platform.BikeNotificationListener
import com.lukeneedham.bar.voice.platform.MicPermissionActivity
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.concurrent.Executors
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Covers the system's 3-button navigation bar with a [NavBarView] of the mic, recent apps and search, and puts a thin [EdgeSwipeView]
 * down each side edge whose inward swipe goes Back. All of it only in portrait, only with 3-button navigation, and not on the
 * lock screen. The long press menu of the circle runs one voice command at a time (Command), or dictates into the field that has
 * the focus (Dictate), whose mic button is on the bar while a keyboard is up. The search button swaps the bar for a
 * [SearchPanelView] with its own keyboard, to open any installed app by name.
 */
class BarAccessibilityService : AccessibilityService(), KoinComponent {

    private val voice: VoiceSession by inject()
    private val captions: CaptionBoard by inject()
    private val dictation: DictationSession by inject()
    private val fieldInserter: AccessibilityFieldInserter by inject()
    private val nicknameRepository: NicknameRepository by inject()
    private val hiddenAppsRepository: HiddenAppsRepository by inject()
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var voiceStateJob: Job? = null
    private var captionJob: Job? = null
    private var callJob: Job? = null

    private val handler = Handler(Looper.getMainLooper())
    private var navBar: NavBarView? = null
    private var barParams: WindowManager.LayoutParams? = null
    private var searchPanel: SearchPanelView? = null
    private var appSearch: AppSearch? = null
    private var searchLoading = false
    private var searchOpening = false
    private var sparePanel: SearchPanelView? = null
    private var matchGeneration = 0
    private val matchExecutor = Executors.newSingleThreadExecutor { Thread(it, "bar-match").apply { isDaemon = true } }
    private val searchLoaded = mutableListOf<() -> Unit>()
    private var recentApps: List<RecentApps.App> = emptyList()
    private var nicknames: Map<String, String> = emptyMap()
    /** The apps the user turned off in their settings: left out of the bar and the search. */
    private var hiddenApps: Set<String> = emptySet()
    private val edgeViews = mutableListOf<EdgeSwipeView>()
    private var edgeBarHeight = 0
    private var refreshQueued = false
    private val settleRefresh = Runnable { refreshApps() }
    private var refreshSequence = 0
    /** The app on screen, as the bar shows it (anticipated from a tap, or loaded from the system). */
    private var currentApp: RecentApps.App? = null
    /** The package a tap on the bar switched to, until the system reports it too, or [pendingUntil] passes. */
    private var pendingPackage: String? = null
    private var pendingUntil = 0L

    private val forceStopper = ForceStopper(this)
    private var menuView: ComposeWindowView? = null
    private val lockScreen = LockScreenWatcher(this) { isLocked -> applyVisibility(isLocked) }
    private val packageChanges = PackageChangeWatcher(this) { reloadSearch() }
    /** Counts the times the installed apps changed, so a load that started before a change is thrown away. */
    private var searchGeneration = 0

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
        hiddenAppsRepository.hidden
            .onEach {
                hiddenApps = it
                recentApps = recentApps.filter { app -> app.packageName !in it }
                navBar?.setApps(recentApps.take(recentsMax))
                refreshApps()
                searchPanel?.let { panel -> showMatches(panel.query()) }
            }
            .launchIn(uiScope)
        fieldInserter.attach(this)
        dictation.events.onEach(::onDictationEvent).launchIn(uiScope)
        lockScreen.start()
        packageChanges.start()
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
            onCloseSearch = { closeSearch() }
            onTaskSwitcher = { performGlobalAction(GLOBAL_ACTION_RECENTS) }
            onPreviousApp = { recentApps.firstOrNull()?.let(::openApp) }
            onApp = ::openApp
            onResult = { app ->
                closeSearch()
                openApp(app)
            }
            onMic = ::onDictateEntry
            onMenu = ::openMenu
            onAppMenu = ::openAppMenu
            onCall = ::returnToCall
        }
        val params = overlayParams(WindowManager.LayoutParams.MATCH_PARENT, height).apply { gravity = Gravity.BOTTOM }
        wm.addView(bar, params)
        barParams = params
        navBar = bar
        voiceStateJob?.cancel()
        voiceStateJob = combine(voice.state, dictation.state) { _, _ -> }.onEach {
            // A new command starts with a bar that has nothing left to read from the last one
            if (voice.state.value == VoiceSessionState.Listening) captions.clear()
            pushVoiceState()
            updateMic()
        }.launchIn(uiScope)
        bar.onCaptionDismissed = { captions.clear() }
        captionJob?.cancel()
        captionJob = captions.text.onEach { bar.setCaption(it) }.launchIn(uiScope)
        callJob?.cancel()
        callJob = BikeNotificationListener.call.onEach { bar.setCallOngoing(it != null) }.launchIn(uiScope)
        addEdgeSwipes(wm, height)
        applyVisibility(lockScreen.isLocked)
        Logger.i("navigation bar added, height=${height}px")
        refreshApps()
        loadSearch()
        prepareSearchPanel()
    }

    private fun removeViews(wm: WindowManager) {
        closeMenu()
        closeSearch(animate = false)
        voiceStateJob?.cancel()
        captionJob?.cancel()
        captions.clear()
        callJob?.cancel()
        voice.cancel()
        dictation.cancel()
        navBar?.let { wm.removeView(it); it.destroy() }
        navBar = null
        sparePanel?.destroy()
        sparePanel = null
        edgeViews.forEach { wm.removeView(it) }
        edgeViews.clear()
        edgeBarHeight = 0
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
        edgeBarHeight = barHeight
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
        updateEdgeHeight()
    }

    /**
     * Ends the edge strips at the top of the keyboard while one is showing: a strip swallows every touch on it, so over the
     * keyboard it would eat the taps on the keys at the screen's edge.
     */
    private fun updateEdgeHeight() {
        if (edgeViews.isEmpty()) return
        val wm = getSystemService(WindowManager::class.java)
        val keyboard = windows.firstOrNull { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }
        val bottom = if (keyboard != null) {
            val bounds = Rect()
            keyboard.getBoundsInScreen(bounds)
            bounds.top
        } else {
            screenHeight(wm) - edgeBarHeight
        }
        val height = bottom.coerceAtLeast(1)
        edgeViews.forEach { view ->
            val params = view.layoutParams as WindowManager.LayoutParams
            if (params.height == height) return@forEach
            params.height = height
            wm.updateViewLayout(view, params)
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
            closeSearch(animate = false)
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
            onCommand = {
                closeMenu()
                onCommandEntry()
            }
            onDictate = {
                closeMenu()
                onDictateEntry()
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
            onAppSettings = {
                closeMenu()
                openAppSettings(app)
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

    /** Opens Bar's own settings for [app]: its nicknames, and whether the bar shows it. */
    private fun openAppSettings(app: RecentApps.App) {
        runCatching {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_APP_SETTINGS_PACKAGE, app.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            )
        }.onFailure { Logger.w("could not open the settings of ${app.packageName}", it) }
    }

    private fun closeMenu() {
        val menu = menuView ?: return
        menuView = null
        getSystemService(WindowManager::class.java).removeView(menu)
        menu.destroy()
    }

    private fun isDictating() = dictation.state.value.phase != DictationPhase.Idle

    /**
     * The entry of Command. The microphone is only asked for here, at the first tap: until then the bar needs no more permissions than it
     * did. A mode is never changed while it listens, so while dictating this only stops the dictation.
     */
    private fun onCommandEntry() {
        when {
            isDictating() -> dictation.onTap()
            MicPermissionActivity.hasMicPermission(this) -> voice.onMicTap()
            else -> MicPermissionActivity.launch(this)
        }
    }

    /** The entry of Dictate, from the menu and from the mic on the bar. While a command is going this only stops the command. */
    private fun onDictateEntry() {
        when {
            voice.state.value != VoiceSessionState.Idle -> voice.onMicTap()
            MicPermissionActivity.hasMicPermission(this) -> dictation.onTap()
            else -> MicPermissionActivity.launch(this)
        }
    }

    /** The mic on the bar shows the state of whichever kind of voice input is going: the circle itself never changes. */
    private fun pushVoiceState() {
        val bar = navBar ?: return
        val phase = dictation.state.value.phase
        val state = when {
            phase == DictationPhase.Listening -> VoiceSessionState.Listening
            phase == DictationPhase.Working -> VoiceSessionState.Working
            else -> voice.state.value
        }
        bar.setVoiceState(state)
    }

    /** The mic is on the bar while a keyboard is showing over a field that can be typed into, and while any voice input is going. */
    private fun updateMic() {
        val bar = navBar ?: return
        val keyboard = windows.any { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }
        val going = isDictating() || voice.state.value != VoiceSessionState.Idle
        bar.setMic(going || (keyboard && fieldInserter.focusedField() != null))
    }

    /** A haptic tick when listening starts and when the text is in; the text on the clipboard is said with a toast, since nothing else shows it. */
    private fun onDictationEvent(event: DictationEvent) {
        when (event) {
            DictationEvent.Started, DictationEvent.Inserted -> Haptics.tap(navBar)
            DictationEvent.Copied -> {
                Haptics.tap(navBar)
                Toast.makeText(this, R.string.dictation_copied, Toast.LENGTH_SHORT).show()
            }

            DictationEvent.NotHeard -> Unit
        }
    }

    /**
     * Swaps the bar for the search, a panel with its own keyboard that sits on the bar's matches. The window cannot take focus,
     * so the system keyboard never shows. It covers the screen down to the bar, so a tap above the panel closes the search. It ends
     * where the bar starts, so the bar window is never touched, removed or added again: for a moment that would show the system's own
     * navigation bar, and the bar would have to compose again from nothing.
     *
     * The bar changes first, at once, so that its animation starts on the very next frame and the touch is seen to have done something.
     * The window of the panel, which is slow to make (a new window, and the first drawing of all its keys), is added two frames later,
     * from a panel made ahead of time, so its work does not fall in the first frames of the animation.
     */
    private fun openSearch() {
        if (searchPanel != null || searchOpening) return
        val bar = navBar ?: return
        searchOpening = true
        bar.showResults(bar.prepare(recentApps), markFirst = false)
        afterFrames(2) {
            if (searchOpening) addSearchWindow()
        }
    }

    /** Runs [action] after [frames] frames have been drawn. */
    private fun afterFrames(frames: Int, action: () -> Unit) {
        Choreographer.getInstance().postFrameCallback {
            if (frames <= 1) action() else afterFrames(frames - 1, action)
        }
    }

    private fun addSearchWindow() {
        searchOpening = false
        val wm = getSystemService(WindowManager::class.java)
        val barHeight = barParams?.height ?: return
        val panel = sparePanel ?: SearchPanelView(this)
        sparePanel = null
        val params = overlayParams(WindowManager.LayoutParams.MATCH_PARENT, screenHeight(wm) - barHeight).apply {
            gravity = Gravity.TOP
        }
        panel.onQuery = ::showMatches
        panel.onOpen = { app ->
            closeSearch()
            openApp(app)
        }
        panel.onClose = { closeSearch() }
        slideIn(panel.keyboard)
        // The panel is the root of the window: it gives Compose the owners it needs, and a tap outside its keyboard closes the search.
        wm.addView(panel, params)
        searchPanel = panel
        loadSearch { if (searchPanel === panel) showMatches(panel.query()) }
    }

    /**
     * Slides the keyboard up from the bottom, from behind the bar, as soon as it has been measured and before it is first drawn,
     * so it never shows in its place for a frame first.
     */
    private fun slideIn(panel: View) {
        panel.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                panel.viewTreeObserver.removeOnPreDrawListener(this)
                panel.translationY = panel.height.toFloat()
                panel.animate().translationY(0f).setDuration(slideMs).setInterpolator(DecelerateInterpolator())
                return true
            }
        })
    }

    /**
     * Makes the next search panel while nothing else is going on. Compose only composes its keys once its window is attached, so this saves
     * building the views and their owners, not the first composition, which happens when the window is added.
     */
    private fun prepareSearchPanel() {
        handler.post { if (sparePanel == null && navBar != null) sparePanel = SearchPanelView(this) }
    }

    /**
     * Loads the apps the search looks through, and draws their icons for the bar, off the main thread, once: then every [afterwards] asked for meanwhile runs on the main thread.
     * Done as soon as the bar is up, so the first key of the first search finds everything ready.
     */
    private fun loadSearch(afterwards: () -> Unit = {}) {
        if (appSearch != null) {
            afterwards()
            return
        }
        searchLoaded.add(afterwards)
        if (searchLoading) return
        searchLoading = true
        val generation = searchGeneration
        Thread {
            val search = AppSearch.load(this)
            navBar?.warmIcons(search.apps)
            handler.post {
                searchLoading = false
                if (generation != searchGeneration) {
                    // The installed apps changed while this was loading: what it found is out of date, so load again.
                    loadSearch()
                    return@post
                }
                appSearch = search
                searchLoaded.toList().also { searchLoaded.clear() }.forEach { it() }
            }
        }.start()
    }

    /** Throws away the apps the search looks through, as an app was installed, updated or removed, and loads them again. */
    private fun reloadSearch() {
        Logger.i("installed apps changed: loading the search again")
        searchGeneration++
        appSearch = null
        if (navBar == null) return
        loadSearch { searchPanel?.let { showMatches(it.query()) } }
        refreshApps()
    }

    /**
     * Shows the apps that match [query] along the bar: the recents, in order, while nothing is typed. Finding them is not done on the main
     * thread, which has the key just typed to draw: a letter or two matches most of the apps, and that is a lot to score and sort. A
     * newer key replaces an older one still being worked out.
     */
    private fun showMatches(query: String) {
        val bar = navBar ?: return
        val generation = ++matchGeneration
        if (query.isBlank()) {
            searchPanel?.showFirstMatch(null)
            bar.showResults(bar.prepare(recentApps), markFirst = false)
            return
        }
        val search = appSearch
        val typed = nicknames
        matchExecutor.execute {
            val hidden = hiddenApps
            val apps = search?.find(query, typed).orEmpty().filter { it.packageName !in hidden }
            val ready = bar.prepare(apps)
            handler.post {
                if (generation != matchGeneration || searchPanel == null) return@post
                searchPanel?.showFirstMatch(ready)
                bar.showResults(ready, markFirst = true)
            }
        }
    }

    /** Closes the search: the keyboard slides down out of sight, behind the bar, and then its window goes. Without [animate] it goes at once. */
    private fun closeSearch(animate: Boolean = true) {
        closeMenu()
        searchOpening = false
        matchGeneration++
        val panel = searchPanel ?: run {
            navBar?.hideResults()
            return
        }
        searchPanel = null
        val wm = getSystemService(WindowManager::class.java)
        // The window may be gone already when the slide ends, if the service was unbound meanwhile.
        val remove = {
            runCatching { wm.removeView(panel) }
            panel.destroy()
        }
        val keyboard = panel.keyboard
        if (animate && keyboard.height > 0) {
            keyboard.animate().cancel()
            keyboard.animate()
                .translationY(keyboard.height.toFloat())
                .setDuration(slideMs)
                .setInterpolator(AccelerateInterpolator())
                .withEndAction { remove() }
        } else {
            remove()
        }
        navBar?.hideResults()
        prepareSearchPanel()
    }

    private fun openApp(app: RecentApps.App) {
        try {
            RecentApps.launch(this, app)
            Logger.i("switching to ${app.packageName}")
        } catch (e: RuntimeException) {
            Logger.w("could not switch to ${app.packageName}", e)
            return
        }
        anticipate(app)
    }

    /**
     * Shows [app] as the one on screen at once, without waiting for the system to report the switch: the app it replaces moves to the
     * front of the recents. Until the system's own state agrees (or [pendingMs] has passed) loads that still show the old state are ignored.
     */
    private fun anticipate(app: RecentApps.App) {
        val bar = navBar ?: return
        if (app.packageName == currentApp?.packageName) return
        recentApps = (listOfNotNull(currentApp) + recentApps.filter { it.packageName != app.packageName }).take(appsMax)
        currentApp = app
        pendingPackage = app.packageName
        pendingUntil = SystemClock.uptimeMillis() + pendingMs
        bar.setApps(recentApps.take(recentsMax))
        if (searchPanel != null) showMatches(searchPanel?.query().orEmpty())
        scheduleRefresh()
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
        val sequence = ++refreshSequence
        Thread {
            val recents = try {
                RecentApps.load(this, appsMax)
            } catch (e: RuntimeException) {
                Logger.w("could not load recent apps", e)
                return@Thread
            }
            handler.post {
                // A newer load is on its way, so this one may already be out of date.
                if (sequence != refreshSequence) return@post
                val pending = pendingPackage
                if (pending != null) {
                    if (recents.current?.packageName == pending || SystemClock.uptimeMillis() > pendingUntil) {
                        pendingPackage = null
                    } else {
                        // The system has not reported the switch yet: keep what the bar anticipated and look again shortly.
                        scheduleRefresh()
                        return@post
                    }
                }
                recentApps = recents.others.filter { it.packageName !in hiddenApps }
                currentApp = recents.current
                navBar?.setApps(recentApps.take(recentsMax))
                if (searchPanel != null) showMatches(searchPanel?.query().orEmpty())
            }
        }.start()
    }

    private fun dpToPx(dp: Int) = (dp * resources.displayMetrics.density).toInt()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Something new came to the front: the apps on the bar are out of date, and the lock screen may have come or gone.
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            updateEdgeHeight()
            updateMic()
        }
        if (event?.eventType == AccessibilityEvent.TYPE_VIEW_FOCUSED) updateMic()
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            updateEdgeHeight()
            updateMic()
            lockScreen.checkSoon()
            scheduleRefresh()
            // The system's usage events can arrive after the window change: look once more when they have settled.
            handler.removeCallbacks(settleRefresh)
            handler.postDelayed(settleRefresh, settleMs)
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
        packageChanges.stop()
        fieldInserter.detach()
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
        /** How long after the last window change the bar looks once more, for usage events that came late. */
        const val settleMs = 1500L
        /** How long an anticipated switch is kept while the system has not reported it. */
        const val pendingMs = 3000L
        /** How long the keyboard takes to slide in or out. */
        const val slideMs = 220L
        /** Only the four most recent apps other than the one on screen are on the bar. */
        const val recentsMax = 4
        /** How many recent apps are kept: the bar shows the first [recentsMax], the search the rest too. */
        const val appsMax = 12
    }
}
