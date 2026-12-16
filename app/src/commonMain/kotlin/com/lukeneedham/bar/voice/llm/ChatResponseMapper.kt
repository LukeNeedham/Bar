package com.lukeneedham.bar.voice.llm

/** The text of the first choice, or null when the response holds none. */
internal fun ChatResponseDto.toReply(): String? =
    choices?.firstNotNullOfOrNull { it.message?.content?.trim()?.ifEmpty { null } }
