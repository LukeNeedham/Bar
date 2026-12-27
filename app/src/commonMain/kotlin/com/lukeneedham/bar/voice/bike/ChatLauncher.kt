package com.lukeneedham.bar.voice.bike

interface ChatLauncher {
    /** Opens the chat of [link] in its app. False when the app is not installed. */
    fun open(link: ChatLink): Boolean

    /** Starts a voice call with the person of [link] in its app. False when the app is not installed or the phone does not know the person's account in it. */
    fun call(link: ChatLink): Boolean
}
