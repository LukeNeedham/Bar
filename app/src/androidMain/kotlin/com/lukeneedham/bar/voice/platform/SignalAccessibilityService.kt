package com.lukeneedham.bar.voice.platform

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.lukeneedham.common.logger.Logger
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Drives Signal's share screen for [SignalHandoff]: finds the contact by its text (typing the name in the search field if it is not listed),
 * opens the conversation and taps the send button. Nodes are found by text, description and id, never by position, and it gives up with
 * the handoff's timeout.
 */
class SignalAccessibilityService : AccessibilityService(), KoinComponent {

    private val handoff: SignalHandoff by inject()
    private val handler = Handler(Looper.getMainLooper())

    private var handledRequest = -1
    private var contactPicked = false
    private var searched = false
    private var sendTapped = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val contact = handoff.contact ?: return
        if (event?.packageName?.toString() != signalPackage) return
        if (handledRequest != handoff.requestId) {
            handledRequest = handoff.requestId
            contactPicked = false
            searched = false
            sendTapped = false
        }
        if (sendTapped) return
        val root = rootInActiveWindow ?: return
        step(root, contact)
    }

    override fun onInterrupt() = Unit

    private fun step(root: AccessibilityNodeInfo, contact: String) {
        if (contactPicked) {
            val send = findSendButton(root) ?: return
            if (click(send)) {
                sendTapped = true
                Logger.i("Tapped send in Signal", tag = "BikeMode")
                // Leave Signal a moment to hand the message over before Bike Mode takes the screen back
                handler.postDelayed({ handoff.finish(true) }, afterSendMs)
            }
            return
        }
        val entry = root.findAccessibilityNodeInfosByText(contact).firstOrNull { !it.isEditable }
        if (entry != null) {
            if (click(entry)) contactPicked = true
            return
        }
        if (!searched) {
            val field = findEditable(root) ?: return
            val arguments = Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, contact)
            }
            searched = field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)
        }
    }

    private fun findSendButton(root: AccessibilityNodeInfo): AccessibilityNodeInfo? =
        root.findAccessibilityNodeInfosByText("Send").firstOrNull {
            it.contentDescription?.toString().equals("Send", ignoreCase = true) ||
                it.viewIdResourceName?.endsWith("send_button") == true
        } ?: root.findAccessibilityNodeInfosByViewId("$signalPackage:id/send_button").firstOrNull()

    private fun findEditable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isEditable) return node
        for (index in 0 until node.childCount) {
            val found = node.getChild(index)?.let { findEditable(it) }
            if (found != null) return found
        }
        return null
    }

    /** Clicks [node], or the nearest ancestor that can be clicked: the text of a row is rarely the clickable part. */
    private fun click(node: AccessibilityNodeInfo): Boolean {
        var target: AccessibilityNodeInfo? = node
        while (target != null && !target.isClickable) target = target.parent
        return target?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
    }

    private companion object {
        const val signalPackage = "org.thoughtcrime.securesms"
        const val afterSendMs = 1500L
    }
}
