package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.lukeneedham.bar.R

/**
 * The menu of the long press on an app icon in the bar, drawn by hand because the system's popups cannot show in a window
 * of the accessibility service. It fills the window above the bar, with the card at the bottom, lined up with the icon at
 * [iconLeft] (screen pixels); a tap anywhere else closes it.
 */
@SuppressLint("ViewConstructor")
class AppMenuView(context: Context, title: String, iconLeft: Int) : FrameLayout(context) {

    var onOpen: (() -> Unit)? = null
    var onAppInfo: (() -> Unit)? = null
    var onNicknames: (() -> Unit)? = null
    var onForceStop: (() -> Unit)? = null
    var onUninstall: (() -> Unit)? = null
    var onClose: (() -> Unit)? = null

    private val density = resources.displayMetrics.density

    init {
        setOnClickListener { onClose?.invoke() }
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            isClickable = true
            setPadding(dp(4), dp(4), dp(4), dp(4))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(context.getColor(R.color.nav_bar_background))
                setStroke(dp(1), Color.argb(80, 255, 255, 255))
            }
            addView(
                TextView(context).apply {
                    text = title
                    setTextColor(Color.argb(160, 255, 255, 255))
                    textSize = 13f
                    maxLines = 1
                    setPadding(dp(16), dp(8), dp(16), dp(4))
                },
            )
            addView(item(R.string.nav_app_open) { onOpen?.invoke() })
            addView(item(R.string.nav_app_info) { onAppInfo?.invoke() })
            addView(item(R.string.nav_app_nicknames) { onNicknames?.invoke() })
            addView(item(R.string.nav_app_force_stop) { onForceStop?.invoke() })
            addView(item(R.string.nav_app_uninstall) { onUninstall?.invoke() })
        }
        addView(
            card,
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.START).apply {
                setMargins(iconLeft.coerceAtLeast(dp(8)), 0, 0, dp(4))
            },
        )
    }

    private fun item(label: Int, action: () -> Unit) = TextView(context).apply {
        text = context.getString(label)
        setTextColor(Color.WHITE)
        textSize = 16f
        gravity = Gravity.CENTER_VERTICAL
        minWidth = dp(160)
        minHeight = dp(48)
        setPadding(dp(16), 0, dp(16), 0)
        isClickable = true
        setOnClickListener { Haptics.tap(it); action() }
    }

    private fun dp(value: Int) = (value * density).toInt()
}
