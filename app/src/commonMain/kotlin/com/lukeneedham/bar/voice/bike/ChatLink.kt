package com.lukeneedham.bar.voice.bike

/** The chat with one person: the [app] they are always messaged in, and their phone [number] in international form (`+447700900123`), which both apps open a chat from. */
data class ChatLink(val app: ChatApp, val number: String)
