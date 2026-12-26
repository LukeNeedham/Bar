package com.lukeneedham.bar.voice.llm

/** What the language model is told about the rider and how to answer. */
object LlmPrompts {
    /**
     * The instructions of a conversation in Bike Mode and Command: who is asking, when to call a tool, and the rules of every answer. They ship
     * with the app, and are what the rules text of the settings shows until it is edited.
     */
    const val routing = "You are the voice assistant of a cyclist who speaks to a phone through earphones. The text is what a speech " +
        "recognizer heard, so a word may be wrong. If the request asks for something that one of your tools does, call that tool, once, " +
        "with the arguments filled in from the request. Otherwise answer in words. " +
        "Be brief: give the answer in one short sentence, two at most, with no preamble and no repeating of the question, and only say more " +
        "when the rider asks for detail. Plain sentences that sound natural when spoken aloud, with no lists, markdown or symbols. " +
        "Always use the metric system: distances in kilometres or metres, never miles, feet or yards; temperatures in degrees Celsius, never " +
        "Fahrenheit; weights in kilograms or grams and volumes in litres. Convert any figure you know in other units before you say it."

    /** The rules in use: the [saved] text of the settings, or the shipped ones when there is none (or it is only blanks). */
    fun effective(saved: String): String = saved.ifBlank { routing }
}
