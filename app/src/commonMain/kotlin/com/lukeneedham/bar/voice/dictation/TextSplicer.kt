package com.lukeneedham.bar.voice.dictation

/** Puts a transcript into the text of a field: at the cursor, or over the selection. Pure, so it is the same in every app. */
object TextSplicer {

    /**
     * [selectionStart] and [selectionEnd] are the field's selection (equal for a plain cursor, either way round for a selection). A negative
     * one means the field has no cursor, and the transcript goes at the end.
     */
    fun splice(text: String, selectionStart: Int, selectionEnd: Int, insert: String): SplicedText {
        val hasCursor = selectionStart >= 0 && selectionEnd >= 0
        val a = if (hasCursor) selectionStart.coerceAtMost(text.length) else text.length
        val b = if (hasCursor) selectionEnd.coerceAtMost(text.length) else text.length
        val start = minOf(a, b)
        val end = maxOf(a, b)
        return SplicedText(text = text.substring(0, start) + insert + text.substring(end), cursor = start + insert.length)
    }
}
