package com.lukeneedham.bar.voice.chat

/** Who a line of a conversation is from: the rider, the language model's words, or what the app did because the model called a tool. */
enum class ChatRole {
    User,
    Assistant,
    Action,
}
