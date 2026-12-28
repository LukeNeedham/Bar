package com.lukeneedham.bar.contacts.ui

import androidx.compose.ui.graphics.ImageBitmap
import com.lukeneedham.bar.contacts.ContactKey
import com.lukeneedham.bar.voice.bike.ChatApp

/** One contact of the page: [photo] is null when the contact has none. [takenApps] are the other apps that another contact already has this number in. */
class ContactItem(
    val number: String,
    val name: String,
    val app: ChatApp,
    val photo: ImageBitmap?,
    val takenApps: Set<ChatApp> = emptySet(),
) {
    val key: ContactKey get() = ContactKey(number, app)
}
