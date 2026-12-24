package com.lukeneedham.bar.voice.dictation

import com.lukeneedham.bar.voice.llm.LlmClient

/** Asks the active language model of the models page to restyle the text. */
class LlmDictationStyler(private val llm: LlmClient) : DictationStyler {

    override suspend fun restyle(text: String, prompt: String): String? =
        llm.complete(prompt, text)?.trim()?.takeIf { it.isNotEmpty() }
}
