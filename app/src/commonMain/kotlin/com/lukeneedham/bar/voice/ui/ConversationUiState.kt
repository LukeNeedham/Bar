package com.lukeneedham.bar.voice.ui

/** [isDeleted] is set once the conversation is gone, so that the page can leave. */
data class ConversationUiState(
    val messages: List<MessageItem> = emptyList(),
    val isDeleted: Boolean = false,
)
