package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Handler
import android.os.Looper
import android.view.ViewConfiguration
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import com.lukeneedham.bar.R
import com.lukeneedham.bar.voice.VoiceSessionState

/**
 * The bar drawn over the system's navigation bar: the most recent apps other than the one on screen, from the left edge, and
 * the search button (the circle) on the right. Long press the circle for a menu with Speak and Tasks. Plain views, since it lives in a window of the accessibility service, which has no
 * Compose host.
 */
@SuppressLint("ViewConstructor")
class NavBarView(context: Context) : FrameLayout(context) {

    var onSearch: (() -> Unit)? = null
    var onCloseSearch: (() -> Unit)? = null
    var onTaskSwitcher: (() -> Unit)? = null
    var onPreviousApp: (() -> Unit)? = null
    var onMic: (() -> Unit)? = null
    var onApp: ((RecentApps.App) -> Unit)? = null
    var onCall: (() -> Unit)? = null
    var onResult: ((RecentApps.App) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val circleButton: ImageView
    private val callButton: ImageView
    private val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    private val resultRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    private val resultScroll = HorizontalScrollView(context).apply {
        isHorizontalScrollBarEnabled = false
        overScrollMode = OVER_SCROLL_NEVER
        visibility = GONE
        addView(resultRow, ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }
    private val appRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL or Gravity.START
    }

    init {
        setBackgroundColor(context.getColor(R.color.nav_bar_background))
        row.addView(
            appRow,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f),
        )
        callButton = button(R.drawable.ic_nav_call, R.string.nav_call).apply {
            setColorFilter(Color.rgb(76, 217, 100))
            visibility = GONE
            setOnClickListener { Haptics.tap(it); onCall?.invoke() }
        }
        row.addView(callButton)
        row.addView(
            resultScroll,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f),
        )
        circleButton = button(R.drawable.ic_nav_search, R.string.nav_search).apply {
            setOnClickListener { Haptics.tap(it); onSearchTap() }
            setOnLongClickListener { Haptics.longPress(it); cancelPendingTap(); showMenu(it); true }
        }
        row.addView(circleButton)
        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    private val tapHandler = Handler(Looper.getMainLooper())
    private var pendingSearch: Runnable? = null
    private var searching = false
    private var voiceState = VoiceSessionState.Idle

    /** One tap opens the search, but only once it is clear no second tap follows: two taps go back to the previous app. */
    private fun onSearchTap() {
        if (voiceState != VoiceSessionState.Idle) {
            onMic?.invoke()
            return
        }
        if (searching) {
            onCloseSearch?.invoke()
            return
        }
        if (pendingSearch != null) {
            cancelPendingTap()
            onPreviousApp?.invoke()
            return
        }
        val search = Runnable {
            pendingSearch = null
            onSearch?.invoke()
        }
        pendingSearch = search
        tapHandler.postDelayed(search, ViewConfiguration.getDoubleTapTimeout().toLong())
    }

    /** The long press menu of the circle: Speak runs one voice command, Tasks opens the system's task switcher. */
    private fun showMenu(anchor: android.view.View) {
        PopupMenu(context, anchor, Gravity.END).apply {
            menu.add(0, MENU_SPEAK, 0, R.string.nav_menu_speak)
            menu.add(0, MENU_TASKS, 1, R.string.nav_menu_tasks)
            setOnMenuItemClickListener {
                when (it.itemId) {
                    MENU_SPEAK -> onMic?.invoke()
                    MENU_TASKS -> onTaskSwitcher?.invoke()
                }
                true
            }
            show()
        }
    }

    private fun cancelPendingTap() {
        pendingSearch?.let { tapHandler.removeCallbacks(it) }
        pendingSearch = null
    }

    /**
     * While searching, the whole bar is one scrolling line of the apps that match: [apps], the best match (the one the
     * keyboard's action key opens) on a lighter plate if [markFirst]. [hideResults] brings the usual bar back.
     */
    fun showResults(apps: List<RecentApps.App>, markFirst: Boolean) {
        searching = true
        appRow.visibility = GONE
        resultScroll.visibility = VISIBLE
        resultRow.removeAllViews()
        apps.forEachIndexed { index, app ->
            resultRow.addView(
                button(null, null).apply {
                    setImageDrawable(app.icon)
                    contentDescription = app.label
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    if (markFirst && index == 0) background = currentBackground()
                    setOnClickListener { Haptics.tap(it); onResult?.invoke(app) }
                },
            )
        }
        resultScroll.scrollTo(0, 0)
    }

    fun hideResults() {
        searching = false
        resultScroll.visibility = GONE
        appRow.visibility = VISIBLE
    }

    /** The circle is red while the phone is listening or recording, and dimmed while it works out and speaks the answer. */
    fun setVoiceState(state: VoiceSessionState) {
        voiceState = state
        circleButton.alpha = if (state == VoiceSessionState.Working) 0.5f else 1f
        circleButton.setColorFilter(if (state == VoiceSessionState.Listening || state == VoiceSessionState.Recording) Color.RED else Color.WHITE)
    }

    /** The green phone at the right of the bar, shown while a call is going on. */
    fun setCallOngoing(ongoing: Boolean) {
        callButton.visibility = if (ongoing) VISIBLE else GONE
    }

    /** Shows [apps], the recent ones other than the app on screen. */
    fun setApps(apps: List<RecentApps.App>) {
        appRow.removeAllViews()
        apps.forEach { app ->
            appRow.addView(
                button(null, null).apply {
                    setImageDrawable(app.icon)
                    contentDescription = app.label
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    setOnClickListener { Haptics.tap(it); onApp?.invoke(app) }
                },
            )
        }
    }

    private fun button(icon: Int?, description: Int?) = ImageView(context).apply {
        layoutParams = LinearLayout.LayoutParams(dp(BUTTON_DP), ViewGroup.LayoutParams.MATCH_PARENT)
        scaleType = ImageView.ScaleType.FIT_CENTER
        setPadding(dp(10), dp(10), dp(10), dp(10))
        icon?.let { setImageResource(it) }
        description?.let { contentDescription = context.getString(it) }
        background = ripple(null)
    }

    /** The best match sits on a slightly lighter grey plate. */
    private fun currentBackground() = ripple(
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(12).toFloat()
            setColor(Color.argb(45, 255, 255, 255))
        },
    )

    private fun ripple(content: GradientDrawable?) = RippleDrawable(
        ColorStateList.valueOf(Color.argb(64, 255, 255, 255)),
        content,
        GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.WHITE) },
    )

    private fun dp(value: Int) = (value * density).toInt()

    private companion object {
        /** Wide enough to be a touch target: 48dp. */
        const val BUTTON_DP = 48
        const val MENU_SPEAK = 1
        const val MENU_TASKS = 2
    }
}
