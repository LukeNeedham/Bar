package com.lukeneedham.bar.voice.dictation

/** The rules of the [DictationMode.Unchanged] mode: there are none, the text stays as it was heard. */
object UnchangedDictationRules : DictationRules {
    override fun apply(text: String): String = text
}
