package com.lukeneedham.bar.voice.wishlist

/** Understands the yes or no that answers "Start work on it now?". A no wins when both are said ("no, not yet"). */
class WishlistAnswerParser {

    fun parse(transcript: String): WishlistAnswer {
        val text = " " + transcript.lowercase().replace(punctuation, " ").replace(spaces, " ").trim() + " "
        return when {
            noWords.any { " $it " in text } -> WishlistAnswer.No
            yesWords.any { " $it " in text } -> WishlistAnswer.Yes
            else -> WishlistAnswer.Unknown
        }
    }

    private companion object {
        val punctuation = Regex("[^a-z0-9' ]")
        val spaces = Regex("\\s+")
        val noWords = listOf("no", "nope", "not now", "not yet", "later", "cancel", "don't", "do not", "never mind", "leave it")
        val yesWords = listOf("yes", "yeah", "yep", "yup", "sure", "ok", "okay", "go ahead", "start", "do it", "please do", "go")
    }
}
