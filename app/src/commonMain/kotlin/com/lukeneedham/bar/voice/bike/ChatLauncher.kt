package com.lukeneedham.bar.voice.bike

interface ChatLauncher {
    /** Opens the chat of [link] in its app. False when the app is not installed. */
    fun open(link: ChatLink): Boolean
}
