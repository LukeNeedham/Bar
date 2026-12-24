package com.lukeneedham.bar.voice.llm

/**
 * What was said to the language model and what it answered, so that a follow-up ("what about the sun?") has its context: the chat API
 * remembers nothing, so the recent exchanges are sent again with every request. In memory only, never saved. A Bike Mode session is
 * one conversation: it ends with [reset], when the rider says so or Bike Mode ends. The oldest exchanges go first when there are more than
 * [maxExchanges] or more than [maxCharacters] of text, so the cost of a request cannot grow without limit.
 */
class Conversation {

    private class Exchange(val question: String, val answer: String)

    private val exchanges = mutableListOf<Exchange>()

    /** Remembers an exchange. Only words are kept: a request that ended in a tool call has no answer and is not added. */
    fun add(question: String, answer: String) {
        exchanges += Exchange(question, answer)
        while (exchanges.size > maxExchanges || (exchanges.size > 1 && characters() > maxCharacters)) exchanges.removeAt(0)
    }

    /** Forgets everything: the next request starts a new topic. */
    fun reset() {
        exchanges.clear()
    }

    /** The messages of a request: the [system] prompt, the exchanges so far, then the new [question]. */
    fun messages(system: String, question: String): List<ChatMessageDto> = buildList {
        add(ChatMessageDto(role = "system", content = system))
        exchanges.forEach { exchange ->
            add(ChatMessageDto(role = "user", content = exchange.question))
            add(ChatMessageDto(role = "assistant", content = exchange.answer))
        }
        add(ChatMessageDto(role = "user", content = question))
    }

    private fun characters(): Int = exchanges.sumOf { it.question.length + it.answer.length }

    companion object {
        const val maxExchanges = 10
        const val maxCharacters = 6000
    }
}
