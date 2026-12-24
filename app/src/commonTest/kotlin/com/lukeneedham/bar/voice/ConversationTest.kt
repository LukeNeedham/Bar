package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.llm.Conversation
import kotlin.test.Test
import kotlin.test.assertEquals

class ConversationTest {

    private fun Conversation.lines(question: String = "next?") = messages("system", question).map { it.role to it.content }

    @Test
    fun aNewConversationIsTheSystemPromptAndTheQuestion() {
        assertEquals(listOf("system" to "system", "user" to "next?"), Conversation().lines())
    }

    @Test
    fun theEarlierExchangesComeBetweenThePromptAndTheNewQuestionInOrder() {
        val conversation = Conversation()
        conversation.add("how far is the moon", "About 384 thousand kilometres.")
        conversation.add("what about the sun", "About 150 million kilometres.")
        assertEquals(
            listOf(
                "system" to "system",
                "user" to "how far is the moon",
                "assistant" to "About 384 thousand kilometres.",
                "user" to "what about the sun",
                "assistant" to "About 150 million kilometres.",
                "user" to "and mars",
            ),
            conversation.lines("and mars"),
        )
    }

    @Test
    fun resettingForgetsEverything() {
        val conversation = Conversation()
        conversation.add("how far is the moon", "Far.")
        conversation.reset()
        assertEquals(listOf("system" to "system", "user" to "next?"), conversation.lines())
    }

    @Test
    fun onlyTheLatestExchangesAreKept() {
        val conversation = Conversation()
        repeat(Conversation.maxExchanges + 5) { conversation.add("question $it", "answer $it") }
        val lines = conversation.lines()
        // The prompt, the kept exchanges (two lines each) and the new question
        assertEquals(1 + 2 * Conversation.maxExchanges + 1, lines.size)
        assertEquals("user" to "question 5", lines[1])
        assertEquals("assistant" to "answer ${Conversation.maxExchanges + 4}", lines[lines.size - 2])
    }

    @Test
    fun longExchangesPushTheOldOnesOutByTheirLength() {
        val conversation = Conversation()
        val long = "x".repeat(Conversation.maxCharacters / 2 + 100)
        conversation.add("first", long)
        conversation.add("second", long)
        val lines = conversation.lines()
        assertEquals(listOf("system" to "system", "user" to "second", "assistant" to long, "user" to "next?"), lines)
    }
}
