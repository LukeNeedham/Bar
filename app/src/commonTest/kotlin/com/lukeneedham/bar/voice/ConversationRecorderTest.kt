package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.chat.ChatMessage
import com.lukeneedham.bar.voice.chat.ChatRole
import com.lukeneedham.bar.voice.chat.ConversationLog
import com.lukeneedham.bar.voice.chat.ConversationRecorder
import com.lukeneedham.bar.voice.chat.ConversationSummary
import com.lukeneedham.bar.voice.chat.LogClock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** A log in memory, which the tests of the conversation pages use too. */
internal class FakeConversationLog : ConversationLog {
    private val started = MutableStateFlow<List<Pair<Long, Long>>>(emptyList())
    val lines = MutableStateFlow<List<ChatMessage>>(emptyList())
    var failing = false
    private var nextId = 1L

    override val conversations: Flow<List<ConversationSummary>> = started.map { all ->
        all.map { (id, startedAtMs) ->
            val own = lines.value.filter { it.conversationId == id }
            ConversationSummary(id, own.firstOrNull { it.role == ChatRole.User }?.text.orEmpty(), startedAtMs, own.maxOfOrNull { it.atMs } ?: startedAtMs, own.size)
        }.sortedByDescending { it.lastAtMs }
    }

    override fun messages(conversationId: Long): Flow<List<ChatMessage>> = lines.map { all -> all.filter { it.conversationId == conversationId } }

    override suspend fun start(atMs: Long): Long {
        check(!failing) { "The database is full" }
        val id = nextId++
        started.value = started.value + (id to atMs)
        return id
    }

    override suspend fun append(conversationId: Long, role: ChatRole, text: String, atMs: Long) {
        check(!failing) { "The database is full" }
        lines.value = lines.value + ChatMessage(lines.value.size + 1L, conversationId, role, text, atMs)
    }

    override suspend fun delete(conversationId: Long) {
        started.value = started.value.filterNot { it.first == conversationId }
        lines.value = lines.value.filterNot { it.conversationId == conversationId }
    }
}

class ConversationRecorderTest {

    private class StepClock : LogClock {
        var now = 1_000L
        override fun nowMs(): Long = now.also { now += 10 }
    }

    @Test
    fun theFirstExchangeStartsAConversationAndTheNextOnesJoinIt() = runTest {
        val log = FakeConversationLog()
        val recorder = ConversationRecorder(log, StepClock())
        recorder.record("how far is the moon", ChatRole.Assistant, "Far.")
        recorder.record("what about the sun", ChatRole.Assistant, "Farther.")

        assertEquals(listOf(1L), log.conversations.first().map { it.id })
        assertEquals(
            listOf(ChatRole.User to "how far is the moon", ChatRole.Assistant to "Far.", ChatRole.User to "what about the sun", ChatRole.Assistant to "Farther."),
            log.lines.value.map { it.role to it.text },
        )
    }

    @Test
    fun aToolCallIsWrittenAsAnAction() = runTest {
        val log = FakeConversationLog()
        ConversationRecorder(log, StepClock()).record("set a timer", ChatRole.Action, "set_timer {\"seconds\":600}")
        assertEquals(listOf(ChatRole.User, ChatRole.Action), log.lines.value.map { it.role })
    }

    @Test
    fun afterAResetTheNextExchangeStartsANewConversation() = runTest {
        val log = FakeConversationLog()
        val recorder = ConversationRecorder(log, StepClock())
        recorder.record("one", ChatRole.Assistant, "1")
        recorder.reset()
        recorder.record("two", ChatRole.Assistant, "2")
        assertEquals(listOf(1L, 1L, 2L, 2L), log.lines.value.map { it.conversationId })
    }

    @Test
    fun theLinesAreWrittenWithTheTimeOfTheClock() = runTest {
        val log = FakeConversationLog()
        ConversationRecorder(log, StepClock()).record("one", ChatRole.Assistant, "1")
        assertEquals(listOf(1_010L, 1_020L), log.lines.value.map { it.atMs })
    }

    @Test
    fun aLogThatCannotBeWrittenDoesNotStopTheAnswer() = runTest {
        val log = FakeConversationLog().apply { failing = true }
        // Nothing is thrown
        ConversationRecorder(log, StepClock()).record("one", ChatRole.Assistant, "1")
        assertEquals(emptyList(), log.lines.value)
    }
}
