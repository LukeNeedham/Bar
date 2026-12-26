package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.whisper.SpeechChoice

/** How the voice test page names an engine. */
internal object EngineName {
    /** "Groq speech, whisper-large-v3-turbo": the name the user gave the model, and the name sent to the service. */
    fun of(choice: SpeechChoice, model: String?): String =
        if (model != null) "${choice.name}, $model" else choice.name
}
