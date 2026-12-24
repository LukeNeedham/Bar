package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.ModelJob

data class ModelUiState(
    val isLoaded: Boolean = false,
    val isNew: Boolean = true,
    val name: String = "",
    val job: ModelJob = ModelJob.SpeechToText,
    /** The jobs that a model can be made for: the job of an existing model cannot change. */
    val jobs: List<ModelJob> = listOf(ModelJob.SpeechToText, ModelJob.LanguageModel, ModelJob.Voice),
    /** The accounts whose provider offers [job]. */
    val accounts: List<ChoiceItem> = emptyList(),
    val accountId: String? = null,
    val modelName: String = "",
    /** What an empty [modelName] means for the account picked: its provider's default; empty when there is none. */
    val defaultModelName: String = "",
    /** The voice of a voice model (for ElevenLabs its id); empty is the provider's default. */
    val voiceName: String = "",
    /** What an empty [voiceName] means for the account picked. */
    val defaultVoiceName: String = "",
    /** What the sample says; empty is a short sentence of the app. */
    val sampleText: String = "",
    val samplePhase: SamplePhase = SamplePhase.Idle,
    /** Why the sample failed, while [samplePhase] is [SamplePhase.Failed]. */
    val sampleError: String = "",
    val canSave: Boolean = false,
)
