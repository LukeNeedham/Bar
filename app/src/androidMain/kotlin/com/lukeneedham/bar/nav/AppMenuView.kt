package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity

/**
 * The root of the window of the menu of the long press on an app icon. The system's popups cannot show in a window of the accessibility service, so
 * the menu ([AppMenuContent]) is Compose in a window of its own: it fills the area above the bar, with the card at the bottom, lined up with the icon
 * at [iconLeft] (screen pixels), and a tap anywhere else closes it. The position is this view's to know, never the composable's. This view is the
 * root of the window, so it gives Compose its owners ([ComposeWindowView]) and gives each tap its haptic feedback.
 */
@SuppressLint("ViewConstructor")
class AppMenuView(context: Context, title: String, iconLeft: Int) : ComposeWindowView(context) {

    var onOpen: (() -> Unit)? = null
    var onAppInfo: (() -> Unit)? = null
    var onAppSettings: (() -> Unit)? = null
    var onForceStop: (() -> Unit)? = null
    var onUninstall: (() -> Unit)? = null
    var onClose: (() -> Unit)? = null

    private val state = AppMenuState(title)

    /** The menu only reports taps. Here they get their haptic feedback. */
    private val callbacks = AppMenuCallbacks(
        onOpen = { Haptics.tap(this); onOpen?.invoke() },
        onAppInfo = { Haptics.tap(this); onAppInfo?.invoke() },
        onAppSettings = { Haptics.tap(this); onAppSettings?.invoke() },
        onForceStop = { Haptics.tap(this); onForceStop?.invoke() },
        onUninstall = { Haptics.tap(this); onUninstall?.invoke() },
    )

    init {
        // A tap outside the card closes the menu; a tap on the card that no item takes is not one.
        setOnClickListener { onClose?.invoke() }
        val card = createComposeView { AppMenuContent(state, callbacks) }
        card.isClickable = true
        val density = resources.displayMetrics.density
        addView(
            card,
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.START).apply {
                setMargins(iconLeft.coerceAtLeast((8 * density).toInt()), 0, 0, (4 * density).toInt())
            },
        )
    }
}
