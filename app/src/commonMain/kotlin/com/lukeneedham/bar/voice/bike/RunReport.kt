package com.lukeneedham.bar.voice.bike

/** What came of carrying out a command from the voice test page. */
sealed interface RunReport {
    /**
     * The command was carried out, without a sound. [commandName] is the command the words came to (the language model's tool calls too), [said] what
     * it would say, in order, and [outcome] what actually came of it (a song that plays, a clock app that did not answer).
     */
    data class Ran(
        val commandName: String,
        val parameters: List<Pair<String, String>>,
        val said: List<String>,
        val outcome: ExecutionOutcome,
        /** The part of the command that waits for a listening of its own, if it has one: the page offers a button for it. */
        val nextStage: CommandStage? = null,
    ) : RunReport

    /** The command was not carried out: a voice message needs the recording turns of Bike Mode. */
    data class NotRun(val commandName: String) : RunReport

    data class Failed(val reason: String) : RunReport
}
