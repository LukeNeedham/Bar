package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.models.BuiltInModels
import com.lukeneedham.bar.voice.whisper.SpeechChoice

data class VoiceTestUiState(
    val phase: VoiceTestPhase = VoiceTestPhase.Idle,
    /** How the next command is given. Everything below the input (the steps, Carry out, Narrate) is the same for both. */
    val input: VoiceTestInput = VoiceTestInput.Voice,
    /** What was typed, while [input] is [VoiceTestInput.Written]. */
    val typedText: String = "",
    /** The command being built, while [input] is [VoiceTestInput.Constructed]; its text is [typedText]. */
    val builder: CommandBuilderUiState = CommandBuilderUiState(),
    val outcome: VoiceTestOutcome = VoiceTestOutcome.None,
    /** The engine that the next listening uses, and only that one. */
    val choice: SpeechChoice = SpeechChoice(BuiltInModels.recognizerModelId, "", isOnDevice = true),
    /** The speech models set up on the models page: one can be picked. */
    val choices: List<SpeechChoice> = emptyList(),
    /** The model of [choice] as saved (the provider's default when none is saved); null for the on-device recognizer. */
    val model: String? = null,
    /** Whether the next listening sends the hints (see SpeechHints) to the engine. */
    val useHints: Boolean = true,
    /** The hints that the listening in progress, or the last one, sent to the engine: empty when the switch was off. */
    val sentHints: List<String> = emptyList(),
    /** The Spotify search of the last result is being sent again. */
    val isRetryingRanking: Boolean = false,
    /** The Spotify App Remote probe. */
    val spotifyProbe: SpotifyProbeUiState = SpotifyProbeUiState(),
)
