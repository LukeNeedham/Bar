package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.view.ViewConfiguration
import android.view.ViewTreeObserver
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lukeneedham.bar.voice.VoiceSessionState

/**
 * The window of the bar: hosts [NavBarContent] in a [androidx.compose.ui.platform.ComposeView]. The lifecycle, saved state and view model store
 * Compose needs come from [ComposeWindowView].
 */
@SuppressLint("ViewConstructor")
class NavBarView(context: Context) : ComposeWindowView(context) {

    var onSearch: (() -> Unit)? = null
    var onCloseSearch: (() -> Unit)? = null
    var onTaskSwitcher: (() -> Unit)? = null
    var onPreviousApp: (() -> Unit)? = null
    var onMic: (() -> Unit)? = null
    var onMenu: (() -> Unit)? = null
    var onApp: ((RecentApps.App) -> Unit)? = null
    /** Long press of an app icon: the app, and the left edge of the icon on screen, which the menu lines up with. */
    var onAppMenu: ((RecentApps.App, Int) -> Unit)? = null
    var onCall: (() -> Unit)? = null
    var onResult: ((RecentApps.App) -> Unit)? = null
    /** Called once, when the first frame with the composition in it has been committed: what the bar does not need for that frame can start. */
    var onFirstFrame: (() -> Unit)? = null
    private var composed = false
    private var watchingFirstFrame = false

    private val icons = NavBarIcons(context)
    /** Draws the icons of [apps] ahead, so showing them later costs nothing. Safe off the main thread. */
    fun warmIcons(apps: List<RecentApps.App>) {
        apps.forEach(icons::of)
    }

    /** Makes [apps] ready to show: their icons drawn, and the way back to the app a touch was on. Safe off the main thread. */
    fun prepare(apps: List<RecentApps.App>) = NavBarShown(apps, apps.map(icons::of))

    /** What the bar shows now, to hand the outside the [RecentApps.App] a touch was on. */
    private var recents = NavBarShown(emptyList(), emptyList())
    private var matches = NavBarShown(emptyList(), emptyList())

    private fun appOf(app: NavBarApp) = matches[app.packageName] ?: recents[app.packageName]

    private var state by mutableStateOf(NavBarState())
    private var searchOpenedAt = 0L

    /** The bar only reports touches. Here they get their haptic feedback, and a position in the window becomes one on the screen. */
    private val callbacks = NavBarCallbacks(
        onCircleTap = { Haptics.tap(this); onSearchTap() },
        onCircleLongPress = { Haptics.longPress(this); onMenu?.invoke() },
        onCall = { Haptics.tap(this); onCall?.invoke() },
        onApp = { Haptics.tap(this); appOf(it)?.let { app -> onApp?.invoke(app) } },
        onAppLongPress = { app, left -> Haptics.longPress(this); appOf(app)?.let { onAppMenu?.invoke(it, screenLeft(left)) } },
        onResult = { Haptics.tap(this); appOf(it)?.let { app -> onResult?.invoke(app) } },
        onResultLongPress = { app, left -> Haptics.longPress(this); appOf(app)?.let { onAppMenu?.invoke(it, screenLeft(left)) } },
    )

    private fun screenLeft(leftInWindow: Int): Int {
        val location = IntArray(2)
        getLocationOnScreen(location)
        return location[0] + leftInWindow
    }

    init {
        addView(
            createComposeView {
                NavBarContent(state, callbacks)
                // The first composition has been applied.
                SideEffect {
                    composed = true
                    StartTiming.mark(StartTiming.composed)
                }
            },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT),
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        watchFirstFrame()
    }

    /**
     * Watches for the first frame: the first draw after the first composition (draws before it are an empty window), and its commit
     * (Android 10 and later; before that, the end of the draw). Then it marks the timing and calls [onFirstFrame] once.
     */
    private fun watchFirstFrame() {
        if (watchingFirstFrame) return
        watchingFirstFrame = true
        viewTreeObserver.addOnDrawListener(object : ViewTreeObserver.OnDrawListener {
            override fun onDraw() {
                if (!composed) return
                StartTiming.mark(StartTiming.firstDraw)
                val committed = {
                    StartTiming.mark(StartTiming.frameCommitted)
                    onFirstFrame?.invoke()
                    onFirstFrame = null
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    viewTreeObserver.registerFrameCommitCallback { post(committed) }
                } else {
                    post(committed)
                }
                // A listener cannot be removed while the draw calls it.
                post { viewTreeObserver.removeOnDrawListener(this) }
            }
        })
    }

    /**
     * One tap opens the search at once, without waiting to see whether a second tap follows. A second tap soon after closes it
     * again and goes back to the previous app; a later one just closes it.
     */
    private fun onSearchTap() {
        if (state.voice != VoiceSessionState.Idle) {
            onMic?.invoke()
            return
        }
        if (state.searching) {
            val quick = SystemClock.uptimeMillis() - searchOpenedAt <= ViewConfiguration.getDoubleTapTimeout()
            onCloseSearch?.invoke()
            if (quick) onPreviousApp?.invoke()
            return
        }
        searchOpenedAt = SystemClock.uptimeMillis()
        onSearch?.invoke()
    }

    /**
     * While searching, the whole bar is one scrolling line of the apps that match: [apps], the best match (the one the
     * icon key beside the search text opens) on a lighter plate if [markFirst]. [hideResults] brings the usual bar back.
     */
    fun showResults(apps: NavBarShown, markFirst: Boolean) {
        matches = apps
        state = state.copy(results = apps.shown, markFirst = markFirst)
    }

    fun hideResults() {
        state = state.copy(results = null, markFirst = false)
    }

    /** The circle is red while the phone is listening or recording, and dimmed while it works out and speaks the answer. */
    fun setVoiceState(voice: VoiceSessionState) {
        state = state.copy(voice = voice)
    }

    /** The green phone at the right of the bar, shown while a call is going on. */
    fun setCallOngoing(ongoing: Boolean) {
        state = state.copy(callOngoing = ongoing)
    }

    /** Shows [apps], the recent ones other than the app on screen. */
    fun setApps(apps: List<RecentApps.App>) {
        recents = prepare(apps)
        state = state.copy(apps = recents.shown)
    }
}
