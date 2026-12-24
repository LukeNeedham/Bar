package com.lukeneedham.bar.voice.chat

/** A conversation in the list: [title] is the first thing the rider said in it, [lastAtMs] is when it last moved. */
data class ConversationSummary(
    val id: Long,
    val title: String,
    val startedAtMs: Long,
    val lastAtMs: Long,
    val messageCount: Int,
)
