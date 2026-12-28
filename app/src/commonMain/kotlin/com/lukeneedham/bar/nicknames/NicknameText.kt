package com.lukeneedham.bar.nicknames

/** The nicknames of an app are typed as one text, separated by commas. */
object NicknameText {
    fun split(text: String?): List<String> = text.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }

    /** The nicknames as the one text that is stored. */
    fun join(nicknames: List<String>): String = nicknames.joinToString(", ")

    /** What a nickname typed by hand becomes: trimmed, and without commas, which separate the stored text. */
    fun clean(typed: String): String = typed.replace(',', ' ').trim().replace(Regex("\\s+"), " ")
}
