package com.lukeneedham.bar.voice.ui

data class VoiceTestUiState(
    val phase: VoiceTestPhase = VoiceTestPhase.Idle,
    val outcome: VoiceTestOutcome = VoiceTestOutcome.None,
)
