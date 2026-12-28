package com.lukeneedham.bar.contacts

import com.lukeneedham.bar.voice.bike.ChatApp

/**
 * What identifies a saved contact: the phone number *and* the app. The same person can be saved once for each app on one number (Abdul in
 * Signal, Abdul in WhatsApp), and under several numbers in one app (Abdul Home, Abdul Work). The name is not part of the key: it is read again
 * from the phone, so it can change.
 */
data class ContactKey(val number: String, val app: ChatApp) {
    /** The same text for the same key, for a list that needs a key it can save. */
    val id: String get() = "$number/${app.name}"
}
