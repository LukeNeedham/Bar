package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.whisper.SpeechEngine

/** What the user configures: the aliases (see [AliasBook]) and the language model that answers everything else. */
data class BikeSettings(
    val aliasesText: String = "",
    val llmEndpoint: String = "",
    val llmApiKey: String = "",
    val llmModel: String = "",
    /** The client ID of the user's own Spotify app, for playing songs by voice. */
    val spotifyClientId: String = "",
    /** The base URL of an OpenAI-compatible transcription endpoint; empty is the default of `WhisperConfig`. */
    val whisperBaseUrl: String = "",
    /** Empty is the default model of `WhisperConfig`. */
    val whisperModel: String = "",
    val whisperApiKey: String = "",
    /** An ISO 639-1 code, or empty for automatic. */
    val whisperLanguage: String = "",
    val commandEngine: SpeechEngine = SpeechEngine.Whisper,
    val dictateEngine: SpeechEngine = SpeechEngine.Whisper,
)
