package com.lukeneedham.bar.voice.taste

/** The user's music as the rest of Bar sees it: what is kept, and a refresh that is only done when it is old. */
interface TasteSource {
    /** What is kept. Never calls the network. */
    suspend fun current(): MusicTaste

    /** Fetches the lists again when they are old (or never came). Meant for the background, never for the path of a command. */
    suspend fun refreshIfStale()

    /** Fetches the lists now. */
    suspend fun refresh()

    /** Remembers that a call answered "Insufficient client scope", so that the settings can ask for the login again. */
    suspend fun markNeedsLogin()
}
