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
 * Also confirms the "Call?" dialog of WhatsApp for [WhatsAppCallHandoff], by tapping its positive button (found by the id of the system dialog
 * button, else by the text "Call"), for a few seconds after a call was asked for.
 *
 * Drives Signal's share screen for [SignalHandoff]: finds the contact by its text (typing the name in the search field if it is not listed),
 * opens the conversation and taps the send button. Nodes are found by text, description and id, never by position, and it gives up with
 * the handoff's timeout.
 */
class SignalAccessibilityService : AccessibilityService(), KoinComponent {

    private val handoff: SignalHandoff by inject()
    private val whatsAppCall: WhatsAppCallHandoff by inject()
    private val handler = Handler(Looper.getMainLooper())

    private var handledRequest = -1
    private var contactPicked = false
    private var searched = false
    private var sendTapped = false
    private var whatsAppHandled = -1
    private var whatsAppLogged = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() == whatsAppPackage) {
            confirmWhatsAppCall()
            return
        }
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

    private fun confirmWhatsAppCall() {
        if (!whatsAppCall.isOpen) return
        if (whatsAppHandled != whatsAppCall.requestId) {
            whatsAppHandled = whatsAppCall.requestId
            whatsAppLogged = false
        }
        val root = rootInActiveWindow ?: return
        val button = root.findAccessibilityNodeInfosByViewId("android:id/button1").firstOrNull()
            ?: root.findAccessibilityNodeInfosByText("Call").firstOrNull { node ->
                node.text?.toString()?.trim().equals("Call", ignoreCase = true) || node.text?.toString()?.trim().equals("Voice call", ignoreCase = true)
            }
        if (button == null) {
            // Said once in the log, so that a dialog that is not found can be read there
            if (!whatsAppLogged) {
                whatsAppLogged = true
                Logger.w("No Call button found in WhatsApp: ${describe(root)}", tag = "BikeMode")
            }
            return
        }
        if (click(button)) {
            Logger.i("Tapped Call in WhatsApp", tag = "BikeMode")
            whatsAppCall.finish()
        }
    }

    /** The text, description and id of what can be clicked, to read in the log. */
    private fun describe(node: AccessibilityNodeInfo): String {
        val own = if (node.isClickable) "[${node.text ?: node.contentDescription ?: ""}|${node.viewIdResourceName ?: ""}]" else ""
        val children = (0 until node.childCount).mapNotNull { node.getChild(it) }.joinToString("") { describe(it) }
        return own + children
    }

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
        const val whatsAppPackage = "com.whatsapp"
        const val afterSendMs = 1500L
    }
}
