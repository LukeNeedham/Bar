package com.lukeneedham.bar.voice.platform

import android.app.Notification
import android.app.PendingIntent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Having notification access is what lets the app find the media session of Spotify. It also watches for the ongoing call
 * notification of whichever app handles a call (the phone, WhatsApp, Signal), whose tap target brings the call back on screen.
 */
class BikeNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() = refreshCall()

    override fun onListenerDisconnected() {
        mutableCall.value = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) = refreshCall()

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refreshCall()

    private fun refreshCall() {
        mutableCall.value = runCatching { activeNotifications.orEmpty().firstNotNullOfOrNull(::toCall) }.getOrNull()
    }

    private fun toCall(sbn: StatusBarNotification): OngoingCall? {
        val notification = sbn.notification
        val isCall = notification.category == Notification.CATEGORY_CALL
        val isOngoing = notification.flags and Notification.FLAG_ONGOING_EVENT != 0
        val intent = notification.contentIntent ?: return null
        if (!isCall || !isOngoing) return null
        return OngoingCall(sbn.packageName, intent)
    }

    /** A call in progress, [open] being what the app's notification does when tapped. */
    class OngoingCall(val packageName: String, val open: PendingIntent)

    companion object {
        private val mutableCall = MutableStateFlow<OngoingCall?>(null)

        /** The call in progress, if any. Only known while notification access is granted. */
        val call: StateFlow<OngoingCall?> = mutableCall
    }
}
