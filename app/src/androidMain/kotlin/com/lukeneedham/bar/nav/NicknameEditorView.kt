package com.lukeneedham.bar.nav

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.lukeneedham.bar.R

/**
 * The editor of the nicknames of one app, shown just above the system keyboard like the search field: the nicknames of the
 * app typed as one text, separated by commas, and Save. [onSave] gets the text as typed; blank removes the nicknames.
 */
@SuppressLint("ViewConstructor")
class NicknameEditorView(context: Context, appLabel: String, current: String) : LinearLayout(context) {

    var onSave: ((String) -> Unit)? = null
    var onClose: (() -> Unit)? = null

    private val density = resources.displayMetrics.density

    /** Back closes the editor even while the keyboard is up, which is when the view would not otherwise see the key. */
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
        // A tap on the panel itself is not a tap outside it, which closes the editor.
        isClickable = true
        setPadding(dp(8), dp(10), dp(8), dp(10))
        background = GradientDrawable().apply {
            setColor(context.getColor(R.color.nav_bar_background))
            cornerRadii = floatArrayOf(dp(16).toFloat(), dp(16).toFloat(), dp(16).toFloat(), dp(16).toFloat(), 0f, 0f, 0f, 0f)
        }
        addView(
            TextView(context).apply {
                text = context.getString(R.string.nav_nicknames_title, appLabel)
                setTextColor(Color.argb(160, 255, 255, 255))
                textSize = 13f
                maxLines = 1
                setPadding(dp(16), 0, dp(16), dp(6))
            },
        )
        field.apply {
            hint = context.getString(R.string.nav_nicknames_hint)
            setHintTextColor(Color.argb(180, 255, 255, 255))
            setTextColor(Color.WHITE)
            textSize = 16f
            maxLines = 1
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = EditorInfo.IME_ACTION_DONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            setPadding(dp(16), 0, dp(8), 0)
            background = GradientDrawable().apply {
                cornerRadius = dp(22).toFloat()
                setColor(Color.argb(60, 255, 255, 255))
            }
            setText(current)
            setSelection(text.length)
            setOnEditorActionListener { _, _, _ ->
                onSave?.invoke(text.toString())
                true
            }
        }
        val fieldRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(field, LayoutParams(0, dp(44), 1f))
            addView(
                TextView(context).apply {
                    text = context.getString(R.string.nav_nicknames_save)
                    setTextColor(Color.WHITE)
                    textSize = 16f
                    gravity = Gravity.CENTER
                    setPadding(dp(16), 0, dp(16), 0)
                    setOnClickListener { Haptics.tap(it); onSave?.invoke(field.text.toString()) }
                },
                LayoutParams(LayoutParams.WRAP_CONTENT, dp(48)),
            )
        }
        addView(fieldRow, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    /** Puts the cursor in the field and asks for the keyboard. */
    fun focusField() {
        field.requestFocus()
        field.post {
            context.getSystemService(InputMethodManager::class.java).showSoftInput(field, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun dp(value: Int) = (value * density).toInt()
}
