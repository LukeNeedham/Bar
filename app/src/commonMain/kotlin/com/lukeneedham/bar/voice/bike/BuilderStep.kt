package com.lukeneedham.bar.voice.bike

/** What can come next in the command being built, as the phrases of the book that fit it so far allow. */
data class BuilderStep(
    /** The words (or options of several words) that can be added now, without repeats, in the order of the book. */
    val words: List<String> = emptyList(),
    /** The names of the free parts that can be filled in now (usually none or one). */
    val slots: List<String> = emptyList(),
    /** Whether what was built so far is a whole phrase of the book. */
    val canFinish: Boolean = false,
    /** The commands that the phrases which still fit belong to. */
    val actions: List<CommandAction> = emptyList(),
)
