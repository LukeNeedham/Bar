package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import com.lukeneedham.bar.R

/**
 * The search, shown in place of the bar while the system keyboard is up: a text field over a row of the apps that match it.
 * The first match has a ring round it, and the keyboard's action key opens it. Sits directly above the keyboard.
 */
@SuppressLint("ViewConstructor")
class SearchPanelView(context: Context) : LinearLayout(context) {

    var onQuery: ((String) -> Unit)? = null
    var onOpen: ((RecentApps.App) -> Unit)? = null
    var onClose: (() -> Unit)? = null

    /** Called with the height of the keyboard whenever it changes, so the window can be lifted above it. */
    var onKeyboardHeight: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private var matches: List<RecentApps.App> = emptyList()
    private val resultRow = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    /** Back closes the search even while the keyboard is up, which is when the view would not otherwise see the key. */
    private val field = object : EditText(context) {
        override fun onKeyPreIme(keyCode: Int, event: KeyEvent): Boolean {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                onClose?.invoke()
                return true
            }
            return super.onKeyPreIme(keyCode, event)
        }
    }

    init {
        orientation = VERTICAL
        setPadding(dp(8), dp(10), dp(8), dp(10))
        background = GradientDrawable().apply {
            setColor(context.getColor(R.color.nav_bar_background))
            cornerRadii = floatArrayOf(dp(16).toFloat(), dp(16).toFloat(), dp(16).toFloat(), dp(16).toFloat(), 0f, 0f, 0f, 0f)
        }
        field.apply {
            hint = context.getString(R.string.search_hint)
            setHintTextColor(Color.argb(180, 255, 255, 255))
            setTextColor(Color.WHITE)
            textSize = 16f
            maxLines = 1
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = EditorInfo.IME_ACTION_GO or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            setPadding(dp(16), 0, dp(8), 0)
            background = GradientDrawable().apply {
                cornerRadius = dp(22).toFloat()
                setColor(Color.argb(60, 255, 255, 255))
            }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    onQuery?.invoke(s?.toString().orEmpty())
                }
            })
            setOnEditorActionListener { _, _, _ ->
                matches.firstOrNull()?.let { onOpen?.invoke(it) }
                true
            }
        }
        val fieldRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(field, LayoutParams(0, dp(44), 1f))
            addView(
                ImageView(context).apply {
                    setImageResource(R.drawable.ic_nav_close)
                    contentDescription = context.getString(R.string.search_close)
                    setPadding(dp(12), dp(12), dp(12), dp(12))
                    setOnClickListener { Haptics.tap(it); onClose?.invoke() }
                },
                LayoutParams(dp(48), dp(48)),
            )
        }
        addView(fieldRow, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        addView(
            HorizontalScrollView(context).apply {
                isHorizontalScrollBarEnabled = false
                overScrollMode = OVER_SCROLL_NEVER
                addView(resultRow, ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT))
            },
            LayoutParams(LayoutParams.MATCH_PARENT, dp(RESULT_ROW_DP)),
        )
    }

    /** Shows [apps], the first one ringed when [typed] (it is what the action key opens); otherwise they are just the recents. */
    fun setResults(apps: List<RecentApps.App>, typed: Boolean) {
        matches = if (typed) apps else emptyList()
        resultRow.removeAllViews()
        apps.forEachIndexed { index, app ->
            resultRow.addView(
                ImageView(context).apply {
                    setImageDrawable(app.icon)
                    contentDescription = app.label
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    if (typed && index == 0) background = ring()
                    setOnClickListener { Haptics.tap(it); onOpen?.invoke(app) }
                },
                LayoutParams(dp(RESULT_DP), dp(RESULT_DP)),
            )
        }
    }

    /** What has been typed so far. */
    fun query() = field.text.toString()

    /** Puts the cursor in the field and asks for the keyboard. */
    fun focusField() {
        field.requestFocus()
        field.post {
            val imm = context.getSystemService(android.view.inputmethod.InputMethodManager::class.java)
            imm.showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
        }
    }

    @Suppress("DEPRECATION")
    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        val keyboard = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            insets.getInsets(WindowInsets.Type.ime()).bottom
        } else {
            insets.systemWindowInsetBottom
        }
        onKeyboardHeight?.invoke(keyboard)
        return super.onApplyWindowInsets(insets)
    }

    private fun ring() = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(12).toFloat()
        setStroke(dp(2), Color.WHITE)
    }

    private fun dp(value: Int) = (value * density).toInt()

    private companion object {
        const val RESULT_DP = 52
        const val RESULT_ROW_DP = 56
    }
}
