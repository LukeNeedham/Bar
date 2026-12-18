package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.lukeneedham.bar.R

/**
 * The search: the text typed so far above the app's own keyboard of letters, a spacebar and a backspace. There is no system
 * keyboard and no text input, so the panel never takes focus. The apps that match are shown in the bar below it; the open key
 * opens the first of them.
 */
@SuppressLint("ViewConstructor")
class SearchPanelView(context: Context) : LinearLayout(context) {

    var onQuery: ((String) -> Unit)? = null
    var onOpen: ((RecentApps.App) -> Unit)? = null
    var onClose: (() -> Unit)? = null

    /** The app the open key opens: the best match, or none while nothing is typed. */
    var firstMatch: RecentApps.App? = null

    private val density = resources.displayMetrics.density
    private var query = ""
    private val queryView = TextView(context)

    init {
        orientation = VERTICAL
        // A tap on the panel itself is not a tap outside it, which closes the search.
        isClickable = true
        setPadding(dp(6), dp(8), dp(6), dp(6))
        background = GradientDrawable().apply {
            setColor(context.getColor(R.color.nav_bar_background))
            cornerRadii = floatArrayOf(dp(28).toFloat(), dp(28).toFloat(), dp(28).toFloat(), dp(28).toFloat(), 0f, 0f, 0f, 0f)
        }
        queryView.apply {
            setTextColor(Color.WHITE)
            textSize = 16f
            maxLines = 1
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), 0, dp(8), 0)
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.argb(60, 255, 255, 255))
            }
        }
        showQuery()
        val fieldRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), 0, dp(6), dp(2))
            addView(queryView, LayoutParams(0, dp(32), 1f))
            addView(
                iconKey(R.drawable.ic_nav_backspace, R.string.search_backspace, dp(56), dp(32)) { backspace() },
                LayoutParams(dp(56), dp(32)).apply { leftMargin = dp(6) },
            )
        }
        addView(fieldRow, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        val letterRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
        letterRows.forEachIndexed { index, letters ->
            val row = keyRow()
            letters.forEach { row.addView(key(it.toString(), 1f) { type(it.toString()) }) }
            // Pad the shorter rows so their keys line up under the top row's.
            if (index == 1) row.setPadding(dp(14), 0, dp(14), 0)
            if (index == 2) row.setPadding(dp(42), 0, dp(42), 0)
            addView(row, LayoutParams(LayoutParams.MATCH_PARENT, dp(KEY_HEIGHT_DP)))
        }
        // Cancel and Go have the same weight, which keeps the spacebar centred between them.
        val bottom = keyRow()
        bottom.addView(iconKey(R.drawable.ic_nav_close, R.string.search_close, 0, 0, weight = 2f) { onClose?.invoke() })
        bottom.addView(key(context.getString(R.string.search_space), 6f) { type(" ") })
        bottom.addView(iconKey(R.drawable.ic_nav_open, R.string.search_go, 0, 0, weight = 2f) { firstMatch?.let { onOpen?.invoke(it) } })
        addView(bottom, LayoutParams(LayoutParams.MATCH_PARENT, dp(KEY_HEIGHT_DP)))
    }

    /** What has been typed so far. */
    fun query() = query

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
        showQuery()
        onQuery?.invoke(query)
    }

    private fun showQuery() {
        if (query.isEmpty()) {
            queryView.text = context.getString(R.string.search_hint)
            queryView.setTextColor(Color.argb(180, 255, 255, 255))
        } else {
            queryView.text = query
            queryView.setTextColor(Color.WHITE)
        }
    }

    private fun keyRow() = LinearLayout(context).apply { orientation = HORIZONTAL }

    private fun keyBackground() = GradientDrawable().apply {
        cornerRadius = dp(8).toFloat()
        setColor(Color.argb(60, 255, 255, 255))
    }

    private fun key(label: String, weight: Float, onTap: () -> Unit): View =
        TextView(context).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            background = keyBackground()
            setOnClickListener { Haptics.tap(it); onTap() }
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, weight).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }
        }

    /** A key drawn as an icon. A [width] of 0 means it takes its [weight] of the row. */
    private fun iconKey(icon: Int, description: Int, width: Int, height: Int, weight: Float = 0f, onTap: () -> Unit): View =
        ImageView(context).apply {
            setImageResource(icon)
            contentDescription = context.getString(description)
            scaleType = ImageView.ScaleType.CENTER
            background = keyBackground()
            setOnClickListener { Haptics.tap(it); onTap() }
            if (width == 0) {
                layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, weight).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }
            }
        }

    private fun dp(value: Int) = (value * density).toInt()

    private companion object {
        const val KEY_HEIGHT_DP = 48
    }
}
