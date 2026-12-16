package com.lukeneedham.bar.nicknames

/** The nicknames of an app are typed as one text, separated by commas. */
object NicknameText {
    fun split(text: String?): List<String> = text.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
}
