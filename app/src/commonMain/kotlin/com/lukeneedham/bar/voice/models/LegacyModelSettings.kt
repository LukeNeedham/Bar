package com.lukeneedham.bar.voice.models

import com.lukeneedham.bar.voice.whisper.SpeechEngine
import com.lukeneedham.bar.voice.whisper.WhisperProfile
import com.lukeneedham.bar.voice.whisper.WhisperProvider

/** The model settings of the builds before the models page, as they are stored: only read, once, by [ModelImport]. Never written back. */
data class LegacyModelSettings(
    val llmEndpoint: String = "",
    val llmApiKey: String = "",
    val llmModel: String = "",
    val whisperProvider: WhisperProvider = WhisperProvider.Groq,
    val groqProfile: WhisperProfile = WhisperProfile(),
    val openAiProfile: WhisperProfile = WhisperProfile(),
    val commandEngine: SpeechEngine = SpeechEngine.Whisper,
    val dictateEngine: SpeechEngine = SpeechEngine.Whisper,
)
