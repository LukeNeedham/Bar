package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.whisper.MicSource
import com.lukeneedham.bar.voice.whisper.SpeechEngine
import com.lukeneedham.bar.voice.whisper.WhisperProfile
import com.lukeneedham.bar.voice.whisper.WhisperProvider

/** What the user configures: the aliases (see [AliasBook]) and the language model that answers the trigger-word command. */
data class BikeSettings(
    val aliasesText: String = "",
    val llmEndpoint: String = "",
    val llmApiKey: String = "",
    val llmModel: String = "",
    /** The client ID of the user's own Spotify app, for playing songs by voice. */
    val spotifyClientId: String = "",
    /** The speech service in use: each has its own saved credentials, so switching keeps both. */
    val whisperProvider: WhisperProvider = WhisperProvider.Groq,
    val groqProfile: WhisperProfile = WhisperProfile(),
    val openAiProfile: WhisperProfile = WhisperProfile(),
    val micSource: MicSource = MicSource.VoiceRecognition,
    /** An ISO 639-1 code, or empty for automatic. */
    val whisperLanguage: String = "",
    val commandEngine: SpeechEngine = SpeechEngine.Whisper,
    val dictateEngine: SpeechEngine = SpeechEngine.Whisper,
) {
    /** The saved credentials of the selected speech service. */
    val activeProfile: WhisperProfile
        get() = profile(whisperProvider)

    fun profile(provider: WhisperProvider): WhisperProfile = when (provider) {
        WhisperProvider.Groq -> groqProfile
        WhisperProvider.OpenAi -> openAiProfile
    }

    fun withActiveProfile(profile: WhisperProfile): BikeSettings = when (whisperProvider) {
        WhisperProvider.Groq -> copy(groqProfile = profile)
        WhisperProvider.OpenAi -> copy(openAiProfile = profile)
    }
}
