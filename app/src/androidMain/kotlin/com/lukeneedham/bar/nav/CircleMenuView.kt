package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity

/**
 * The root of the window of the menu of the long press on the circle. The system's popups cannot show in a window of the accessibility service, so
 * the menu ([CircleMenuContent]) is Compose in a window of its own: it fills the area above the bar, with the card at the bottom right, over the
 * circle, and a tap anywhere else closes it. This view is the root of the window, so it gives Compose its owners ([ComposeWindowView]), places the
 * card and gives each tap its haptic feedback.
 */
@SuppressLint("ViewConstructor")
class CircleMenuView(context: Context) : ComposeWindowView(context) {

    var onCommand: (() -> Unit)? = null
    var onDictate: (() -> Unit)? = null
    var onTasks: (() -> Unit)? = null
    var onClose: (() -> Unit)? = null

    /** The menu only reports taps. Here they get their haptic feedback. */
    private val callbacks = CircleMenuCallbacks(
        onCommand = { Haptics.tap(this); onCommand?.invoke() },
        onDictate = { Haptics.tap(this); onDictate?.invoke() },
        onTasks = { Haptics.tap(this); onTasks?.invoke() },
    )

    init {
        // A tap outside the card closes the menu; a tap on the card that no item takes is not one.
        setOnClickListener { onClose?.invoke() }
        val card = createComposeView { CircleMenuContent(callbacks) }
        card.isClickable = true
        val density = resources.displayMetrics.density
        addView(
            card,
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.END).apply {
                setMargins(0, 0, (8 * density).toInt(), (4 * density).toInt())
            },
        )
    }
}
