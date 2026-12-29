package com.lukeneedham.bar.contacts

import com.lukeneedham.bar.voice.bike.ChatApp
import kotlinx.serialization.Serializable

/** A person picked from the phone's contacts, with the [app] they are always messaged in. [number] is international (`+447700900123`); with the [app] it is the id ([key]). [photoPath] is the copy of their photo kept by Bar. */
@Serializable
data class SavedContact(
    val number: String,
    val name: String,
    val app: ChatApp,
    val photoPath: String? = null,
) {
    val key: ContactKey get() = ContactKey(number, app)
}
