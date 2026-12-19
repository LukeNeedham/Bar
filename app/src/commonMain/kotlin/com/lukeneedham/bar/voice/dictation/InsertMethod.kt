package com.lukeneedham.bar.voice.dictation

/** How a transcript got into a field. */
enum class InsertMethod {
    /** Through the clipboard: it goes in at the cursor and keeps the undo history and the spans of the field. */
    Paste,

    /** By writing the whole text of the field back, with the transcript spliced in. */
    SetText,
}
