package com.lukeneedham.bar.voice.dictation

/** The order of tries to get a transcript into a field: paste first, and only if that fails, set the text. */
object InsertStrategy {

    /** The method that worked, or null when the field refused both. [setText] is not called when [paste] worked. */
    fun run(paste: () -> Boolean, setText: () -> Boolean): InsertMethod? = when {
        paste() -> InsertMethod.Paste
        setText() -> InsertMethod.SetText
        else -> null
    }
}
