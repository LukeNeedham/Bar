package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.chat.ConversationSummary

/** Turns a [ConversationSummary] into what the list shows. */
object ConversationItemMapper {
    fun toItem(summary: ConversationSummary): ConversationItem =
        ConversationItem(summary.id, summary.title, ChatTimeText.format(summary.lastAtMs), summary.messageCount)
}
