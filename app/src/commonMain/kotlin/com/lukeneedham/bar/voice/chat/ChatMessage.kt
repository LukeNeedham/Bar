package com.lukeneedham.bar.voice.chat

/** One line of a conversation: [atMs] is when it was said, in milliseconds since the epoch. */
data class ChatMessage(
    val id: Long,
    val conversationId: Long,
    val role: ChatRole,
    val text: String,
    val atMs: Long,
)
