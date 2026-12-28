package com.lukeneedham.bar.voice.bike

/** One phrase of the command book, split into the pieces that the command builder offers, in order. */
data class BuilderPhrase(
    val action: CommandAction,
    val elements: List<BuilderElement>,
)
