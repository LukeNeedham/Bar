package com.lukeneedham.bar.voice.bike

/** One command of the cheat sheet: what [action] can be said with, in every way the command book allows. */
data class CommandSheetItem(
    val action: CommandAction,
    val phrases: List<List<PhrasePart>>,
    /** How much the command changes by default; only meaningful when there are [variants]. */
    val steps: Int,
    val variants: List<StepVariant>,
)

/** Saying one of [words] changes the command by [steps] instead. */
data class StepVariant(
    val words: List<String>,
    val steps: Int,
)
