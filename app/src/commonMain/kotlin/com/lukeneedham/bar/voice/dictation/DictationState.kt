package com.lukeneedham.bar.voice.dictation

/** Where dictation is. [elapsedMs] and [level] (0 to 1) are only meaningful while listening; both come from the session, not from a clock. */
data class DictationState(
    val phase: DictationPhase = DictationPhase.Idle,
    val elapsedMs: Long = 0,
    val level: Float = 0f,
)
