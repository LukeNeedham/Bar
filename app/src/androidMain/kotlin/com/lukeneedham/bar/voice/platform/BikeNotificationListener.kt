package com.lukeneedham.bar.voice.platform

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Having notification access is what lets the app find the media session of Spotify. It also watches for the ongoing call
 * notification of whichever app handles a call (the phone, WhatsApp, Signal), whose tap target brings the call back on screen.
 */
class BikeNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        Logger.i("notification listener connected", tag = "Call")
        refreshCall()
    }

    override fun onListenerDisconnected() {
        mutableCall.value = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) = refreshCall()

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refreshCall()

    private fun refreshCall() {
        val all = runCatching { activeNotifications.orEmpty() }.getOrElse {
            Logger.w("cannot read notifications", it, tag = "Call")
            return
        }
        val call = all.firstNotNullOfOrNull(::toCall)
        // Log whenever the set of notifications changes, so a call that is not recognised can be seen in the log.
        val seen = all.joinToString { describe(it) }
        if (seen != lastSeen || call?.packageName != mutableCall.value?.packageName) {
            lastSeen = seen
            Logger.i("call=${call?.packageName} notifications=$seen", tag = "Call")
        }
        mutableCall.value = call
    }

    private var lastSeen = ""

    private fun describe(sbn: StatusBarNotification): String {
        val n = sbn.notification
        val template = n.extras?.getString(Notification.EXTRA_TEMPLATE)?.substringAfterLast('$')
        return "${sbn.packageName}[category=${n.category},flags=${n.flags},template=$template,tap=${n.contentIntent != null}]"
    }

    private fun toCall(sbn: StatusBarNotification): OngoingCall? {
        val notification = sbn.notification
        val extras = notification.extras
        val isCall = notification.category == Notification.CATEGORY_CALL ||
            extras?.getString(Notification.EXTRA_TEMPLATE)?.endsWith("CallStyle") == true
        val keepsShowing = notification.flags and
            (Notification.FLAG_ONGOING_EVENT or Notification.FLAG_FOREGROUND_SERVICE) != 0
        if (!isCall || !keepsShowing) return null
        // Some apps (Signal, while a call is being set up) post no tap action: open the app itself instead.
        val intent = notification.contentIntent
        val launch = packageManager.getLaunchIntentForPackage(sbn.packageName)
            ?.let { PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE) }
        return (intent ?: launch)?.let { OngoingCall(sbn.packageName, it) }
    }

    /** A call in progress, [open] being what the app's notification does when tapped. */
    class OngoingCall(val packageName: String, val open: PendingIntent)

    companion object {
        private val mutableCall = MutableStateFlow<OngoingCall?>(null)

        /** The call in progress, if any. Only known while notification access is granted. */
        val call: StateFlow<OngoingCall?> = mutableCall
    }
}
