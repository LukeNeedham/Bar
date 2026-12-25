package com.lukeneedham.bar.voice.bike

/** What came of carrying out a command from the voice test page. */
sealed interface RunReport {
    /** The command was carried out, and what it says was spoken. [commandName] is the command the words came to, for the language model's tool calls too. */
    data class Ran(val commandName: String, val parameters: List<Pair<String, String>>) : RunReport

    /** The command was not carried out: a voice message needs the recording turns of Bike Mode. */
    data class NotRun(val commandName: String) : RunReport

    data class Failed(val reason: String) : RunReport
}
