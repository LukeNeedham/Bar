package com.lukeneedham.bar.voice.bike

/** What the current recording is for: a spoken command, the voice message itself, or the answer to "hear it, send it". */
enum class RecordingKind {
    Command,
    VoiceMessage,
    Confirmation,

    /** The answer to "Did you mean A, or B?" when asking which song to play. */
    SongChoice,

    /** The words of a wishlist item, or the answer to "Start work on it now?". */
    Wishlist,
}
