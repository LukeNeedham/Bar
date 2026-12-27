package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.Serializable

/** A messaging app that a chat can be opened in by deep link. */
@Serializable
enum class ChatApp(val aliasWord: String) {
    Signal("signal"),
    WhatsApp("whatsapp"),
    ;

    companion object {
        fun fromAliasWord(word: String): ChatApp? = entries.firstOrNull { it.aliasWord == word.lowercase() }
    }
}
