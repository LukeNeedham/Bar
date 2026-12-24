package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.chat.ChatMessage

/** Turns a [ChatMessage] into what the page shows. */
object MessageItemMapper {
    fun toItem(message: ChatMessage): MessageItem = MessageItem(message.id, message.role, message.text, ChatTimeText.format(message.atMs))
}
