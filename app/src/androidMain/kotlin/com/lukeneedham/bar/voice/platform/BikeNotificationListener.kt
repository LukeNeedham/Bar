package com.lukeneedham.bar.voice.platform

import android.service.notification.NotificationListenerService

/** Does nothing itself: having notification access is what lets the app find the media session of Spotify. */
class BikeNotificationListener : NotificationListenerService()
