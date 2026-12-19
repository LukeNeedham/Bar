package com.lukeneedham.bar.nav

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityNodeInfo
import com.lukeneedham.common.logger.Logger

/**
 * Force stops an app the way a person would, because Android lets only the system do it directly: opens the app's info page
 * in the settings, taps Force stop and then OK in the dialog it asks, and goes Back out of the settings. The button is found
 * by the text the settings app itself uses (so it works in any language), and the page is polled rather than watched for
 * events, so the service does not need to listen to the content of every window. It gives up after [attemptsMax] tries.
 */
class ForceStopper(private val service: AccessibilityService) {

    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    private enum class Step { PressForceStop, ConfirmDialog, GoBack }

    fun forceStop(packageName: String) {
        if (running) return
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val settingsPackage = service.packageManager.resolveActivity(intent, 0)?.activityInfo?.packageName
        val label = settingsPackage?.let { stringOf(it, "force_stop") } ?: "Force stop"
        try {
            service.startActivity(intent)
        } catch (e: RuntimeException) {
            Logger.w("could not open app info of $packageName", e)
            return
        }
        running = true
        Logger.i("force stopping $packageName")
        poll(Step.PressForceStop, label, 0)
    }

    private fun poll(step: Step, label: String, attempt: Int) {
        handler.postDelayed({
            if (attempt >= attemptsMax) {
                Logger.w("force stop gave up at $step")
                running = false
                return@postDelayed
            }
            val root = service.rootInActiveWindow
            when (step) {
                Step.PressForceStop -> {
                    val button = root?.let { find(it, label) }
                    when {
                        button == null -> poll(step, label, attempt + 1)
                        !button.isEnabled -> {
                            // Nothing to stop: the app is not running.
                            Logger.i("force stop: the app is already stopped")
                            poll(Step.GoBack, label, attemptsMax - 1)
                        }
                        else -> {
                            click(button)
                            poll(Step.ConfirmDialog, label, 0)
                        }
                    }
                }
                Step.ConfirmDialog -> {
                    val ok = root?.findAccessibilityNodeInfosByViewId(dialogOkId)?.firstOrNull()
                    if (ok == null) {
                        poll(step, label, attempt + 1)
                    } else {
                        click(ok)
                        poll(Step.GoBack, label, attemptsMax - 1)
                    }
                }
                Step.GoBack -> {
                    service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
                    running = false
                }
            }
        }, if (attempt == 0) firstDelayMs else pollMs)
    }

    /** The clickable node showing [label]: the text node itself, or the closest parent that takes the tap. */
    private fun find(root: AccessibilityNodeInfo, label: String): AccessibilityNodeInfo? {
        val text = root.findAccessibilityNodeInfosByText(label).firstOrNull() ?: return null
        var node: AccessibilityNodeInfo? = text
        while (node != null && !node.isClickable) node = node.parent
        return node
    }

    private fun click(node: AccessibilityNodeInfo) {
        node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun stringOf(pkg: String, name: String): String? = try {
        val resources = service.packageManager.getResourcesForApplication(pkg)
        val id = resources.getIdentifier(name, "string", pkg)
        if (id == 0) null else resources.getString(id)
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val dialogOkId = "android:id/button1"
        const val firstDelayMs = 600L
        const val pollMs = 250L
        const val attemptsMax = 20
    }
}
