package com.lukeneedham.bar.voice.taste

/** The answer of one call about the user's music. */
sealed interface TasteCall<out T> {
    data class Ok<T>(val value: T) : TasteCall<T>

    /** Spotify is not connected. */
    data object NotConnected : TasteCall<Nothing>

    /** 403: the token has not the scope (the user logged in before Bar asked for it). */
    data object NeedsLogin : TasteCall<Nothing>

    data class Failed(val reason: String) : TasteCall<Nothing>
}
