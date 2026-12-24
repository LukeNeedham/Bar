package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.dictation.DictationMode
import com.lukeneedham.bar.voice.whisper.MicSource

/**
 * What the user configures on the voice commands page: the aliases (see [AliasBook]), Spotify, the microphone, the speech language and Dictate's style.
 * The models, their keys and addresses are on the models page (see `ModelRepository`).
 */
data class BikeSettings(
    val aliasesText: String = "",
    /** The client ID of the user's own Spotify app, for playing songs by voice. */
    val spotifyClientId: String = "",
    val micSource: MicSource = MicSource.VoiceRecognition,
    /** An ISO 639-1 code, or empty for automatic. */
    val whisperLanguage: String = "",
    /** Dictate sends the transcript to the language model to be tidied into the user's way of typing (see `DictationCleaner`). */
    val isDictationStyleOn: Boolean = true,
    /** The way of typing Dictate follows. */
    val dictationMode: DictationMode = DictationMode.Informal,
    /** The instructions for the language model, for each mode that has its own; a mode with none (or an empty text) uses `DictationMode.defaultPrompt`. */
    val dictationStylePrompts: Map<DictationMode, String> = emptyMap(),
)
