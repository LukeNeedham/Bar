package com.lukeneedham.bar.voice.dictation

/**
 * A way of typing that Dictate follows: its own fixed rules and its own instructions for the language model. The user picks one in the
 * voice settings. To add a mode (a formal one, say), add an entry with its rules and its default instructions, and a name in `strings.xml`.
 */
enum class DictationMode(
    val rules: DictationRules,
    /** The instructions for the language model when the user has not written their own for this mode. */
    val defaultPrompt: String,
) {
    /** How the user types messages to friends: short forms, hardly any full stops, no comma that introduces a subclause. */
    Informal(InformalDictationRules, InformalStylePrompt.default),
}
