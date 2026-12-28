package com.lukeneedham.bar.voice.bike

/** What came of carrying out a command, beyond what was said: the voice test page shows it, so that a failure is not only heard. */
sealed interface ExecutionOutcome {
    /** It did what it was asked: the music, the time, a timer, an alarm, a note, an app, a navigation, words said. */
    data object Done : ExecutionOutcome

    data object PlayingSong : ExecutionOutcome

    data object AskedWhichSong : ExecutionOutcome

    data object SpotifyNotConnected : ExecutionOutcome

    /** The song could not be played; [reason] is what Spotify (or the search) answered. */
    data class PlayFailed(val reason: String) : ExecutionOutcome

    /** The clock app did not set, cancel or show the timer or alarm. */
    data object ClockFailed : ExecutionOutcome

    data object NavigationFailed : ExecutionOutcome

    data object AppNotFound : ExecutionOutcome

    /** The name has no chat set up in the aliases (an app and a number). */
    data object NoChat : ExecutionOutcome

    /** The messaging app did not open the chat (it is not installed). */
    data object ChatFailed : ExecutionOutcome

    /** The messaging app did not start the call: it is not installed, or the phone has no account of the person in it. */
    data object CallFailed : ExecutionOutcome

    data object NoteFailed : ExecutionOutcome

    /** The wishlist item was started but not given: its words come in the next listening, which a test does not do. Nothing was added. */
    data object WishlistNeedsItem : ExecutionOutcome
}
