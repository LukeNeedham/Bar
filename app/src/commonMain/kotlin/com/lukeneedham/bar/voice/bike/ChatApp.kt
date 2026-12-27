package com.lukeneedham.bar.voice.bike

/** A messaging app that a chat can be opened in by deep link. */
enum class ChatApp(val aliasWord: String) {
    Signal("signal"),
    WhatsApp("whatsapp"),
    ;

    companion object {
        fun fromAliasWord(word: String): ChatApp? = entries.firstOrNull { it.aliasWord == word.lowercase() }
    }
}
