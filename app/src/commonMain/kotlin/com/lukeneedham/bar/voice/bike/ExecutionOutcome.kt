package com.lukeneedham.bar.voice.bike

/** What came of carrying out a command, beyond what was said: the voice test page shows it, so that a failure is not only heard. */
enum class ExecutionOutcome(val isSuccess: Boolean) {
    /** It did what it was asked: the music, the time, a timer, an alarm, a note, an app, a navigation, words said. */
    Done(true),
    PlayingSong(true),
    AskedWhichSong(true),
    SpotifyNotConnected(false),
    PlayFailed(false),

    /** The clock app did not set, cancel or show the timer or alarm. */
    ClockFailed(false),
    NavigationFailed(false),
    AppNotFound(false),
    NoteFailed(false),
}
