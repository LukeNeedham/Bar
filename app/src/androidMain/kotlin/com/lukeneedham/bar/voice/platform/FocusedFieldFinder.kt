package com.lukeneedham.bar.voice.platform

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import com.lukeneedham.bar.voice.dictation.FieldRef
import com.lukeneedham.bar.voice.dictation.NodeSearch

/** Finds the text field with the input focus in the app on screen. It only finds. */
class FocusedFieldFinder(private val service: AccessibilityService) {

    /** The focused field, only when it can be typed into: editable and not a password. */
    fun find(): AccessibilityNodeInfo? {
        val root = service.rootInActiveWindow ?: return null
        val node = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: findByWalking(root) ?: return null
        return node.takeIf { it.isEditable && !it.isPassword }
    }

    /**
     * Compose answers `findFocus` only for a field that it saw **become** focused. A field that is already focused when its screen first
     * appears (a text field that asks for the focus as it opens, like the feedback note of a debug build) is never reported, so `findFocus`
     * says there is none while the keyboard is up on it. Every node still says whether it has the input focus, so the tree is walked for it
     * (which also makes Compose remember it, so `findFocus` works from then on).
     */
    private fun findByWalking(root: AccessibilityNodeInfo): AccessibilityNodeInfo? =
        NodeSearch.firstMatch(
            root = root,
            limit = WALK_LIMIT,
            children = { node -> (0 until node.childCount).mapNotNull { node.getChild(it) } },
            matches = { it.isFocused && it.isEditable },
        )

    /** The same field has the same key, whenever it is found. */
    fun refOf(node: AccessibilityNodeInfo) = FieldRef("${node.packageName}/${node.viewIdResourceName}/${node.hashCode()}")

    /** The text of [node], which is empty while the field shows its hint in place of text. */
    fun textOf(node: AccessibilityNodeInfo): String {
        val showsHint = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && node.isShowingHintText
        return if (showsHint) "" else node.text?.toString().orEmpty()
    }

    private companion object {
        /** Nodes looked at when walking: each child is a call to the other app. */
        const val WALK_LIMIT = 300
    }
}
