package com.lukeneedham.bar.voice.platform

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import com.lukeneedham.bar.voice.dictation.FieldRef

/** Finds the text field with the input focus in the app on screen. It only finds. */
class FocusedFieldFinder(private val service: AccessibilityService) {

    /** The focused field, only when it can be typed into: editable and not a password. */
    fun find(): AccessibilityNodeInfo? {
        val node = service.rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return null
        return node.takeIf { it.isEditable && !it.isPassword }
    }

    /** The same field has the same key, whenever it is found. */
    fun refOf(node: AccessibilityNodeInfo) = FieldRef("${node.packageName}/${node.viewIdResourceName}/${node.hashCode()}")

    /** The text of [node], which is empty while the field shows its hint in place of text. */
    fun textOf(node: AccessibilityNodeInfo): String {
        val showsHint = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && node.isShowingHintText
        return if (showsHint) "" else node.text?.toString().orEmpty()
    }
}
