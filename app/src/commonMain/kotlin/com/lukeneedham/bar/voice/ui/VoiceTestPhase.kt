package com.lukeneedham.bar.voice.ui

/** Where the one listening of the voice test page is. */
enum class VoiceTestPhase {
    Idle,
    Listening,

    /** The recording ended and the transcript is being waited for. */
    Working,

    /** The command is being carried out. */
    Running,

    /** What the command said is being spoken. */
    Speaking,
}
