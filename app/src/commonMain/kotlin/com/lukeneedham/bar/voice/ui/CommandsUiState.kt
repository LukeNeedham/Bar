package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.CommandSheetItem

data class CommandsUiState(
    val items: List<CommandSheetItem> = emptyList(),
    /** May be said before or after any command. */
    val politeWords: List<String> = emptyList(),
)
