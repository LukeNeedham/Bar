package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.lukeneedham.bar.R

/**
 * The search: the text typed so far above the app's own keyboard of letters, a spacebar and a backspace. There is no system
 * keyboard and no text input, so the panel never takes focus. The apps that match are shown in the bar below it; the square key
 * beside the text, which shows its icon, opens the first of them.
 */
@SuppressLint("ViewConstructor")
class SearchPanelView(context: Context) : LinearLayout(context) {

    var onQuery: ((String) -> Unit)? = null
    var onOpen: ((RecentApps.App) -> Unit)? = null
    var onClose: (() -> Unit)? = null

    /** The app the square key beside the text opens: the best match, or none while nothing is typed. */
    var firstMatch: RecentApps.App? = null
        set(value) {
            field = value
            if (value == null) {
                // Say plainly that there is nothing to open, rather than leave the key blank.
                appKey.setImageResource(R.drawable.ic_nav_no_match)
                appKey.contentDescription = context.getString(R.string.search_no_match)
                appKey.scaleType = ImageView.ScaleType.CENTER
            } else {
                // The bar shows the same icon, so the key gets a copy of its own rather than sharing one drawable's state.
                appKey.setImageDrawable(value.icon.constantState?.newDrawable()?.mutate() ?: value.icon)
                appKey.contentDescription = value.label
                appKey.scaleType = ImageView.ScaleType.FIT_CENTER
            }
        }

    private val density = resources.displayMetrics.density
    private var query = ""
    private val queryView = TextView(context)
    private val appKey = ImageView(context)
    private val letterRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    private val maxKeys = letterRows.maxOf { it.length }
    private val keyRows = mutableListOf<View>()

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
            // The query is centred in the plate, which fills the row between the cancel key and the app key.
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(8), 0)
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
            // Cancel on the left and the app key on the right are the same size, so the query is centred between them.
            addView(
                ImageView(context).apply {
                    setImageResource(R.drawable.ic_nav_close)
                    contentDescription = context.getString(R.string.search_close)
                    scaleType = ImageView.ScaleType.CENTER
                    background = topKeyBackground()
                    setOnClickListener { Haptics.tap(it); onClose?.invoke() }
                },
                LayoutParams(dp(TOP_KEY_DP), dp(TOP_KEY_DP)).apply { rightMargin = dp(6) },
            )
            addView(queryView, LayoutParams(0, dp(TOP_KEY_DP), 1f))
            appKey.apply {
                scaleType = ImageView.ScaleType.CENTER
                setImageResource(R.drawable.ic_nav_no_match)
                contentDescription = context.getString(R.string.search_no_match)
                setPadding(dp(5), dp(5), dp(5), dp(5))
                // The same full-size plate as the cancel key on the other side, so the two are symmetrical.
                background = topKeyBackground()
                setOnClickListener { firstMatch?.let { app -> Haptics.tap(it); onOpen?.invoke(app) } }
            }
            addView(appKey, LayoutParams(dp(TOP_KEY_DP), dp(TOP_KEY_DP)).apply { leftMargin = dp(6) })
        }
        addView(fieldRow, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        // The row with the most keys sets the width of every key: the row's width divided by its number of keys. Every other key is
        // that wide too, and as tall, so the shorter rows are centred with spacers at their ends. The keys touch, with the gap
        // between them drawn inside each key, so no tap lands on a dead spot between two keys.
        letterRows.forEachIndexed { index, letters ->
            val row = keyRow()
            val edge = (maxKeys - letters.length) / 2f
            val isBottom = index == letterRows.lastIndex
            // On the bottom row the free space either side of the letters holds the spacebar on the left and backspace on the right.
            if (edge > 0f) {
                if (isBottom) row.addView(key("", edge, context.getString(R.string.search_space)) { type(" ") })
                else row.addView(spacer(edge))
            }
            letters.forEach { row.addView(key(it.toString(), 1f, null) { type(it.toString()) }) }
            if (edge > 0f) {
                if (isBottom) row.addView(iconKey(R.drawable.ic_nav_backspace, R.string.search_backspace, edge) { backspace() })
                else row.addView(spacer(edge))
            }
            addRow(row)
        }
    }

    private fun addRow(row: View) {
        keyRows += row
        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, 0))
    }

    /** Sizes the key rows once the width is known: a key is square, as wide as the row is wide over the most keys in a row. */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val keySize = (MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight) / maxKeys
        keyRows.forEach { it.layoutParams.height = keySize }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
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

    /** The plate of the cancel key and the app key: the whole square, with no inset, so both are the same and their icons are as large as can be. */
    private fun topKeyBackground() = GradientDrawable().apply {
        cornerRadius = dp(8).toFloat()
        setColor(Color.argb(60, 255, 255, 255))
    }

    /** The look of a key: a rounded plate, inset by half the gap to its neighbours, which the key's own touch area includes. */
    private fun keyBackground() = InsetDrawable(
        GradientDrawable().apply {
            cornerRadius = dp(8).toFloat()
            setColor(Color.argb(60, 255, 255, 255))
        },
        dp(KEY_GAP_DP) / 2,
    )

    private fun spacer(weight: Float) = View(context).apply { layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, weight) }

    private fun key(label: String, weight: Float, description: String?, onTap: () -> Unit): View =
        TextView(context).apply {
            text = label
            contentDescription = description
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            background = keyBackground()
            setOnClickListener { Haptics.tap(it); onTap() }
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, weight)
        }

    /** A key drawn as an icon, taking its [weight] of the row. */
    private fun iconKey(icon: Int, description: Int, weight: Float, onTap: () -> Unit): View =
        ImageView(context).apply {
            setImageResource(icon)
            contentDescription = context.getString(description)
            scaleType = ImageView.ScaleType.CENTER
            background = keyBackground()
            setOnClickListener { Haptics.tap(it); onTap() }
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, weight)
        }

    private fun dp(value: Int) = (value * density).toInt()

    private companion object {
        const val KEY_GAP_DP = 6

        /** The size of the cancel key and the app key either side of the query. */
        const val TOP_KEY_DP = 40
    }
}
