package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.chat.ChatRole

/** A line of a conversation as the page shows it: [timeText] is when it was said, already formatted. */
data class MessageItem(val id: Long, val role: ChatRole, val text: String, val timeText: String)
