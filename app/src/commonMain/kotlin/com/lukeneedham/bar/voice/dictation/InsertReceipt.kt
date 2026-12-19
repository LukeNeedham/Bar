package com.lukeneedham.bar.voice.dictation

/** What an insert did to [field], to take it back: its text [before] and [after], and where the insert began. */
data class InsertReceipt(val field: FieldRef, val before: String, val after: String, val start: Int)
