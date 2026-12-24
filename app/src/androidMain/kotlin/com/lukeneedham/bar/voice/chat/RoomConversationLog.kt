package com.lukeneedham.bar.voice.chat

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The [ConversationLog] in the Room database. */
class RoomConversationLog(database: ChatDatabase) : ConversationLog {

    private val dao = database.dao()

    override val conversations: Flow<List<ConversationSummary>> = dao.conversations().map { rows ->
        rows.map { ConversationSummary(it.id, it.title, it.startedAtMs, it.lastAtMs, it.messageCount) }
    }

    override fun messages(conversationId: Long): Flow<List<ChatMessage>> = dao.messages(conversationId).map { rows ->
        rows.map { ChatMessage(it.id, it.conversationId, roleOf(it.role), it.text, it.atMs) }
    }

    override suspend fun start(atMs: Long): Long = dao.insertConversation(ConversationEntity(startedAtMs = atMs))

    override suspend fun append(conversationId: Long, role: ChatRole, text: String, atMs: Long) {
        dao.insertMessage(MessageEntity(conversationId = conversationId, role = role.name, text = text, atMs = atMs))
    }

    override suspend fun delete(conversationId: Long) = dao.deleteConversation(conversationId)

    /** A name that this build does not know (a row of a build of another branch) is the model's words, so the line still shows. */
    private fun roleOf(name: String): ChatRole = ChatRole.entries.firstOrNull { it.name == name } ?: ChatRole.Assistant
}
