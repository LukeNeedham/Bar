package com.lukeneedham.bar.voice.bike

/** What the cheat sheet shows: the [items], and the [politeWords] that may be said before or after any of them. */
data class CommandSheet(
    val items: List<CommandSheetItem>,
    val politeWords: List<String>,
)
