package com.lukeneedham.bar.voice.models

import com.lukeneedham.bar.voice.tts.VoiceProvider
import com.lukeneedham.bar.voice.whisper.WhisperProvider

/**
 * What an account is with: a service the app supports, or a built-in entry that needs no credentials. [jobs] is code, not stored data, so
 * a provider can offer one more job later (the OpenAI voice) without changing what is saved.
 */
enum class ProviderKind(
    val jobs: Set<ModelJob>,
    val defaultBaseUrl: String,
    /** The account is not usable without a key. */
    val needsKey: Boolean,
    /** The account is not usable without an address. */
    val needsAddress: Boolean,
    val isBuiltIn: Boolean,
) {
    OpenAi(setOf(ModelJob.SpeechToText, ModelJob.LanguageModel, ModelJob.Voice), WhisperProvider.OpenAi.defaultBaseUrl, needsKey = true, needsAddress = false, isBuiltIn = false),
    Groq(setOf(ModelJob.SpeechToText, ModelJob.LanguageModel), WhisperProvider.Groq.defaultBaseUrl, needsKey = true, needsAddress = false, isBuiltIn = false),

    /** The ElevenLabs voices, which is all it offers here. A voice model's voice name is the voice id. */
    ElevenLabs(setOf(ModelJob.Voice), VoiceProvider.ElevenLabs.defaultBaseUrl, needsKey = true, needsAddress = false, isBuiltIn = false),

    /** Any OpenAI compatible endpoint: an address, and a key if the endpoint wants one. */
    Custom(setOf(ModelJob.SpeechToText, ModelJob.LanguageModel), "", needsKey = false, needsAddress = true, isBuiltIn = false),

    /** The phone's own speech recognizer. */
    PhoneRecognizer(setOf(ModelJob.SpeechToText), "", needsKey = false, needsAddress = false, isBuiltIn = true),

    /** The phone's own text-to-speech voice. */
    PhoneVoice(setOf(ModelJob.Voice), "", needsKey = false, needsAddress = false, isBuiltIn = true),
    ;

    /** The model name that an empty name means, for [job]. */
    fun defaultModel(job: ModelJob): String = when (this) {
        OpenAi -> when (job) {
            ModelJob.SpeechToText -> WhisperProvider.OpenAi.defaultModel
            ModelJob.LanguageModel -> "gpt-4o-mini"
            ModelJob.Voice -> VoiceProvider.OpenAi.defaultModel
        }
        ElevenLabs -> if (job == ModelJob.Voice) VoiceProvider.ElevenLabs.defaultModel else ""
        Groq -> if (job == ModelJob.SpeechToText) WhisperProvider.Groq.defaultModel else if (job == ModelJob.LanguageModel) "llama-3.3-70b-versatile" else ""
        Custom -> if (job == ModelJob.SpeechToText) "whisper-1" else ""
        PhoneRecognizer, PhoneVoice -> ""
    }

    /** The voice the provider speaks with when a voice model names none; empty when it has no voice job. */
    val defaultVoice: String
        get() = voiceProvider?.defaultVoice.orEmpty()

    /** The cloud voice client behind this provider; null when it offers no cloud voice. */
    val voiceProvider: VoiceProvider?
        get() = when (this) {
            OpenAi -> VoiceProvider.OpenAi
            ElevenLabs -> VoiceProvider.ElevenLabs
            else -> null
        }

    /** The name shown for the provider and given to a new account. */
    val displayName: String
        get() = when (this) {
            OpenAi -> "OpenAI"
            Groq -> "Groq"
            ElevenLabs -> "ElevenLabs"
            Custom -> "Custom"
            PhoneRecognizer, PhoneVoice -> "Phone"
        }

    /** The provider of the speech usage ledger. */
    val speechProvider: WhisperProvider
        get() = when (this) {
            OpenAi -> WhisperProvider.OpenAi
            Groq -> WhisperProvider.Groq
            else -> WhisperProvider.Custom
        }
}
