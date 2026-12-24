package com.lukeneedham.bar.voice.dictation

/**
 * A way of typing that Dictate follows: its own fixed rules and its own instructions for the language model. The user picks one in the
 * voice settings. To add a mode (a formal one, say), add an entry with its rules and its default instructions, and a name in `strings.xml`.
 */
enum class DictationMode(
    val rules: DictationRules,
    /** Whether the language model tidies the text in this mode; if not, nothing is sent anywhere. */
    val usesLanguageModel: Boolean,
    /** The instructions for the language model when the user has not written their own for this mode. */
    val defaultPrompt: String,
) {
    /** How the user types messages to friends: short forms, hardly any full stops, no comma that introduces a subclause. */
    Informal(InformalDictationRules, usesLanguageModel = true, defaultPrompt = InformalStylePrompt.default),

    /** Dictate types what the recognizer heard, with no rule and no language model; only "new line" and "new paragraph" are still turned into line breaks. */
    Unchanged(UnchangedDictationRules, usesLanguageModel = false, defaultPrompt = ""),
}
