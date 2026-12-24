package com.lukeneedham.bar.voice.dictation

/**
 * What Dictate does to a transcript before it is typed, in three steps: the static rules (and "new line" / "new paragraph"), the language
 * model for the rules that take judgement, and the static rules again, because the model is not always obeyed. The model's text is only used
 * when it kept every word and line break ([DictationWordGuard]); otherwise, or when it is not available, the text of the first step is typed.
 */
class DictationCleaner(private val styler: DictationStyler) {

    suspend fun clean(transcript: String): String {
        val first = DictationStaticRules.apply(DictationFormatter.format(transcript))
        if (first.isEmpty()) return first
        val restyled = styler.restyle(first)?.let { DictationStaticRules.apply(it) }
        return restyled?.takeIf { DictationWordGuard.keepsWords(first, it) } ?: first
    }
}
