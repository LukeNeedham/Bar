package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.chat.ChatMessage
import com.lukeneedham.bar.voice.chat.ChatRole
import com.lukeneedham.bar.voice.ui.ChatTimeText
import com.lukeneedham.bar.voice.ui.ConversationItemMapper
import com.lukeneedham.bar.voice.ui.ConversationViewModel
import com.lukeneedham.bar.voice.ui.ConversationsViewModel
import com.lukeneedham.bar.voice.ui.MessageItemMapper
import com.lukeneedham.bar.voice.chat.ConversationSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ConversationPagesTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun aTimeIsWrittenInTheGivenTimeZone() {
        // 2026-12-24 09:12 UTC
        val ms = 1_798_103_520_000L
        assertEquals("2026-12-24 09:12", ChatTimeText.format(ms, TimeZone.UTC))
    }

    @Test
    fun aSummaryBecomesAListItem() {
        val item = ConversationItemMapper.toItem(ConversationSummary(7, "how far is the moon", 1_798_103_000_000L, 1_798_103_520_000L, 4))
        assertEquals(7, item.id)
        assertEquals("how far is the moon", item.title)
        assertEquals(4, item.messageCount)
    }

    @Test
    fun aMessageKeepsItsRoleAndText() {
        val item = MessageItemMapper.toItem(ChatMessage(3, 1, ChatRole.Action, "set_timer {}", 1_798_103_520_000L))
        assertEquals(ChatRole.Action, item.role)
        assertEquals("set_timer {}", item.text)
    }

    @Test
    fun theListShowsTheConversationThatMovedLastFirst() = kotlinx.coroutines.test.runTest(dispatcher) {
        val log = FakeConversationLog()
        val first = log.start(1_000L)
        val second = log.start(2_000L)
        log.append(first, ChatRole.User, "old question", 5_000L)
        log.append(second, ChatRole.User, "new question", 3_000L)
        val viewModel = ConversationsViewModel(log)
        settle()
        assertEquals(listOf("old question", "new question"), viewModel.uiState.value.conversations.map { it.title })
    }

    @Test
    fun aConversationShowsItsLinesInOrderAndCanBeDeleted() = kotlinx.coroutines.test.runTest(dispatcher) {
        val log = FakeConversationLog()
        val id = log.start(1_000L)
        log.append(id, ChatRole.User, "how far is the moon", 1_001L)
        log.append(id, ChatRole.Assistant, "Far.", 1_002L)
        val viewModel = ConversationViewModel(log)
        viewModel.open(id)
        settle()
        assertEquals(listOf("how far is the moon", "Far."), viewModel.uiState.value.messages.map { it.text })
        assertFalse(viewModel.uiState.value.isDeleted)

        viewModel.onDelete()
        settle()
        assertTrue(viewModel.uiState.value.isDeleted)
        assertEquals(emptyList(), log.lines.value)
    }
}
