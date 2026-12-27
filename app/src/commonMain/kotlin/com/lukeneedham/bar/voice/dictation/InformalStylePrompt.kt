package com.lukeneedham.bar.voice.dictation

/** The instructions the language model gets in the [DictationMode.Informal] mode when the user has not written their own on the voice settings page. */
object InformalStylePrompt {

    const val default: String = "You tidy a voice transcript. The speaker writes informally, always uses British spellings and avoids full stops. " +
        "Reply with the tidied text alone."
}
