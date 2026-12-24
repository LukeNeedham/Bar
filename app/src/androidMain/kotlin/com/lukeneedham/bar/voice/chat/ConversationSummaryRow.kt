package com.lukeneedham.bar.voice.chat

/** What the list of conversations reads in one query: see [ChatDao.conversations]. */
data class ConversationSummaryRow(
    val id: Long,
    val title: String,
    val startedAtMs: Long,
    val lastAtMs: Long,
    val messageCount: Int,
)
