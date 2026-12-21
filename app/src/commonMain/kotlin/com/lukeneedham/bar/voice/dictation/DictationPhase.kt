package com.lukeneedham.bar.voice.dictation

enum class DictationPhase {
    Idle,
    Listening,

    /** The recording is over and the text is on its way into the field. */
    Working,
}
