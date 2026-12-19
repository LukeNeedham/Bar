package com.lukeneedham.bar.voice.dictation

/** The text field with the input focus in the app on screen, and putting text into it. */
interface FieldInserter {
    /** The focused field, or null when there is none, or it is not editable, or it holds a password. */
    fun focusedField(): FieldRef?

    /** Inserts [text] at the cursor of [field], over the selection. Null when the field refused every way. */
    fun insert(field: FieldRef, text: String): InsertReceipt?

    /** Takes [receipt] back, only if the field still holds what the insert left in it. False when it has changed since. */
    fun undo(receipt: InsertReceipt): Boolean
}
