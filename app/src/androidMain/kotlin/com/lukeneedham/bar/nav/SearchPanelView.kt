package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import android.widget.FrameLayout
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The window of the search: as big as the window the service adds (the screen down to the bar), so a tap outside the keyboard closes the search.
 * The keyboard, [SearchPanelContent] in a [ComposeView], sits at its bottom. The window belongs to the accessibility service, which has no activity
 * to give Compose a lifecycle, a saved state and a view model store, so this view, the root of the window, is all three, by hand.
 *
 * Compose only composes the keyboard once the window is attached, so a panel made ahead of time ([BarAccessibilityService.prepareSearchPanel]) has
 * built its views but not yet its keys.
 */
@SuppressLint("ViewConstructor")
class SearchPanelView(context: Context) : FrameLayout(context), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    var onQuery: ((String) -> Unit)? = null
    var onOpen: ((RecentApps.App) -> Unit)? = null
    var onClose: (() -> Unit)? = null

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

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
    val keyboard = ComposeView(context)

    init {
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        // The window's root is this view, which is where Compose looks for the owners.
        setViewTreeLifecycleOwner(this)
        setViewTreeSavedStateRegistryOwner(this)
        setViewTreeViewModelStoreOwner(this)
        // A tap outside the keyboard closes the search; a tap on the keyboard that no key takes is not one.
        setOnClickListener { onClose?.invoke() }
        keyboard.apply {
            isClickable = true
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(this@SearchPanelView))
            setContent { AppTheme { SearchPanelContent(state, callbacks) } }
        }
        addView(keyboard, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    /** Ends the lifecycle for good, once the window is taken down. */
    fun destroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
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
