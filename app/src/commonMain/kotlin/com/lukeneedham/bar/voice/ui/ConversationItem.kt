package com.lukeneedham.bar.voice.ui

/** A conversation as the list shows it: [title] is the first thing the rider said (empty when nothing was), [lastText] is when it last moved. */
data class ConversationItem(val id: Long, val title: String, val lastText: String, val messageCount: Int)
