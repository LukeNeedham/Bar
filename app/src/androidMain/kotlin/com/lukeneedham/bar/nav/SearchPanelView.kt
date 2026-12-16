package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import com.lukeneedham.bar.R

/**
 * The search field, shown just above the system keyboard. The apps that match it are shown in the bar below the keyboard;
 * the keyboard's action key opens the first of them.
 */
@SuppressLint("ViewConstructor")
class SearchPanelView(context: Context) : LinearLayout(context) {

    var onQuery: ((String) -> Unit)? = null
    var onOpen: ((RecentApps.App) -> Unit)? = null
    var onClose: (() -> Unit)? = null

    private val density = resources.displayMetrics.density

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
        // A tap on the panel itself is not a tap outside it, which closes the search.
        isClickable = true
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
                firstMatch?.let { onOpen?.invoke(it) }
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
    }

    /** The app the keyboard's action key opens: the best match, or none while nothing is typed. */
    var firstMatch: RecentApps.App? = null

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

    private fun dp(value: Int) = (value * density).toInt()
}
