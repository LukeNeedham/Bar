package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.Serializable

/** All commands, tried in order: the first phrase that matches wins. */
@Serializable
data class CommandBookDto(
    /** Words that may come before or after any command, such as "please". */
    val politeWords: List<String> = emptyList(),
    val commands: List<CommandDto>,
)
