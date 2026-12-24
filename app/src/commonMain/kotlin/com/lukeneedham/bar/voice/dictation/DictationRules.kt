package com.lukeneedham.bar.voice.dictation

/** The fixed rules of a [DictationMode]: plain text in, plain text out, line breaks kept. Applying them twice gives the same text as once. */
interface DictationRules {
    fun apply(text: String): String
}
