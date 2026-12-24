package com.lukeneedham.bar.voice.dictation

import com.lukeneedham.bar.voice.bike.SettingsRepository

/**
 * What Dictate does to a transcript before it is typed, in three steps: the fixed rules of the chosen [DictationMode] (and "new line" /
 * "new paragraph"), the language model for the rules that take judgement, and the fixed rules again, because the model is not always obeyed.
 * The model's text is only used when it kept every word and line break ([DictationWordGuard]); otherwise, or when it is not
 * available, the text of the first step is typed. A mode that does not use the language model (Unchanged) stops after the first step.
 */
class DictationCleaner(
    private val styler: DictationStyler,
    private val settings: SettingsRepository,
) {

    suspend fun clean(transcript: String): String {
        val saved = settings.load()
        val mode = saved.dictationMode
        val first = mode.rules.apply(DictationFormatter.format(transcript))
        if (first.isEmpty() || !mode.usesLanguageModel) return first
        val prompt = saved.dictationStylePrompts[mode].orEmpty().ifBlank { mode.defaultPrompt }
        val restyled = styler.restyle(first, prompt)?.let { mode.rules.apply(it) }
        return restyled?.takeIf { DictationWordGuard.keepsWords(first, it) } ?: first
    }
}
