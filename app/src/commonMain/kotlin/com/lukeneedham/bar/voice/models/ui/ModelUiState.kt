package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.ModelJob

/** The settings of one choice of a use case: the model name and, for a voice, the voice and a sample of it. */
data class ModelUiState(
    val isLoaded: Boolean = false,
    /** The name of the choice: the account, for one that was made from an account. */
    val title: String = "",
    val job: ModelJob = ModelJob.SpeechToText,
    val modelName: String = "",
    /** What an empty [modelName] means for the account: its provider's default; empty when there is none. */
    val defaultModelName: String = "",
    /** The voice of a voice model (for ElevenLabs its id); empty is the provider's default. */
    val voiceName: String = "",
    /** What an empty [voiceName] means for the account. */
    val defaultVoiceName: String = "",
    /** What the sample says; empty is a short sentence of the app. */
    val sampleText: String = "",
    val samplePhase: SamplePhase = SamplePhase.Idle,
    /** Why the sample failed, while [samplePhase] is [SamplePhase.Failed]. */
    val sampleError: String = "",
)
