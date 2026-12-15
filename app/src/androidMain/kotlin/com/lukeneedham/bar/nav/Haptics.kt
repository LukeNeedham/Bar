package com.lukeneedham.bar.nav

import android.view.HapticFeedbackConstants
import android.view.View

/** The bar's haptic feedback. It goes through the view, so it follows the system's "touch feedback" setting. */
object Haptics {

    /** A light tap: a press on something. */
    fun tap(view: View?) = view?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

    fun longPress(view: View?) = view?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
}
