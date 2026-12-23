package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.whisper.SpeechChoice

data class VoiceTestUiState(
    val phase: VoiceTestPhase = VoiceTestPhase.Idle,
    val outcome: VoiceTestOutcome = VoiceTestOutcome.None,
    /** The engine that the next listening uses, and only that one. */
    val choice: SpeechChoice = SpeechChoice.Groq,
    /** The model of [choice] as saved (the provider's default when none is saved); null for the on-device recognizer. */
    val model: String? = null,
    /** The Spotify search of the last result is being sent again. */
    val isRetryingRanking: Boolean = false,
)
