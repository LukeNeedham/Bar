package com.lukeneedham.bar.nav

import android.content.Context
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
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
 * The root view of a window that the accessibility service adds and that shows Compose. Such a window has no activity to give Compose a
 * lifecycle, a saved state and a view model store, so this view is all three, by hand, and sets them on itself: Compose looks for them on the
 * root view of the window, so the view added to the `WindowManager` must be this one (or a subclass), never a plain layout around it.
 *
 * The lifecycle is resumed on attach and back to created on detach, so taking the window off and putting it back does not end the
 * composition; only [destroy] does. Subclasses make their [ComposeView]s with [createComposeView], and keep the wiring to Android (haptics,
 * positions, callbacks) to themselves, so the composables stay pure UI.
 */
abstract class ComposeWindowView(context: Context) : FrameLayout(context), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    init {
        savedStateController.performAttach()
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        setViewTreeLifecycleOwner(this)
        setViewTreeSavedStateRegistryOwner(this)
        setViewTreeViewModelStoreOwner(this)
    }

    /** A [ComposeView] showing [content] in `AppTheme`, whose composition ends only with this view's lifecycle, not when it is detached. */
    protected fun createComposeView(content: @Composable () -> Unit): ComposeView = ComposeView(context).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(this@ComposeWindowView))
        setContent { AppTheme { content() } }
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
}
