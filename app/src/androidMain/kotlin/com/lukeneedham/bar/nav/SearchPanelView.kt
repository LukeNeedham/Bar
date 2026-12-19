package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * The window of the search: as big as the window the service adds (the screen down to the bar), so a tap outside the keyboard closes the search.
 * The keyboard, [SearchPanelContent] in a [androidx.compose.ui.platform.ComposeView], sits at its bottom. This view is the root of the window, so it
 * gives Compose its owners ([ComposeWindowView]).
 *
 * Compose only composes the keyboard once the window is attached, so a panel made ahead of time ([BarAccessibilityService.prepareSearchPanel]) has
 * built its views but not yet its keys.
 */
@SuppressLint("ViewConstructor")
class SearchPanelView(context: Context) : ComposeWindowView(context) {

    var onQuery: ((String) -> Unit)? = null
    var onOpen: ((RecentApps.App) -> Unit)? = null
    var onClose: (() -> Unit)? = null

    private var query = ""
    /** The app the app key opens, the one [state] shows the icon of. */
    private var firstApp: RecentApps.App? = null
    private var state by mutableStateOf(SearchPanelState())

    /** The panel only reports touches. Here they get their haptic feedback and change the query. */
    private val callbacks = SearchPanelCallbacks(
        onType = { Haptics.tap(this); type(it) },
        onBackspace = { Haptics.tap(this); backspace() },
        onClose = { Haptics.tap(this); onClose?.invoke() },
        onOpen = { firstApp?.let { app -> Haptics.tap(this); onOpen?.invoke(app) } },
    )

    /** The keyboard, which the service slides in and out. */
    val keyboard = createComposeView { SearchPanelContent(state, callbacks) }

    init {
        // A tap outside the keyboard closes the search; a tap on the keyboard that no key takes is not one.
        setOnClickListener { onClose?.invoke() }
        keyboard.isClickable = true
        addView(keyboard, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
    }

    /** What has been typed so far. */
    fun query() = query

    /**
     * The app the app key beside the text opens: the first of [matches], or none (null) while nothing is typed. The icons are made already
     * ([NavBarView.prepare], off the main thread), so showing the key costs nothing.
     */
    fun showFirstMatch(matches: NavBarShown?) {
        firstApp = matches?.apps?.firstOrNull()
        state = state.copy(firstMatch = matches?.shown?.firstOrNull())
    }

    private fun type(text: String) {
        query += text
        changed()
    }

    private fun backspace() {
        if (query.isEmpty()) return
        query = query.dropLast(1)
        changed()
    }

    private fun changed() {
        state = state.copy(query = query)
        onQuery?.invoke(query)
    }
}
