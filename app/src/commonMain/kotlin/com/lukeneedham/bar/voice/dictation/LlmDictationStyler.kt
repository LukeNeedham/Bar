package com.lukeneedham.bar.voice.dictation

import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.llm.LlmClient

/** Asks the active language model of the models page to restyle the text, with the style prompt of the voice settings (or [DictationStylePrompt.default]). */
class LlmDictationStyler(
    private val llm: LlmClient,
    private val settings: SettingsRepository,
) : DictationStyler {

    override suspend fun restyle(text: String): String? {
        val saved = settings.load()
        if (!saved.isDictationStyleOn) return null
        val prompt = saved.dictationStylePrompt.ifBlank { DictationStylePrompt.default }
        return llm.complete(prompt, text)?.trim()?.takeIf { it.isNotEmpty() }
    }
}
