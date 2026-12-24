package com.lukeneedham.bar.voice.chat

import kotlinx.coroutines.flow.Flow

/** Where the conversations with the language model are kept, to read them again later. */
interface ConversationLog {
    /** Every conversation, the one that moved last first. Emits again on every change. */
    val conversations: Flow<List<ConversationSummary>>

    /** The lines of a conversation, the oldest first. Emits again on every change. */
    fun messages(conversationId: Long): Flow<List<ChatMessage>>

    /** Starts a conversation, and returns its id. */
    suspend fun start(atMs: Long): Long

    suspend fun append(conversationId: Long, role: ChatRole, text: String, atMs: Long)

    suspend fun delete(conversationId: Long)
}
