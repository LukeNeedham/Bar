package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.songs.TitleNormalizer

/** Understands the few words said after "Did you mean A, or B?". */
class SongChoiceParser(
    private val normalizer: TitleNormalizer = TitleNormalizer(),
) {

    fun parse(transcript: String): SongChoiceAnswer {
        val words = normalizer.words(transcript).toSet()
        return when {
            words.any { it in noWords } || ("never" in words && "mind" in words) -> SongChoiceAnswer.No
            words.any { it in secondWords } -> SongChoiceAnswer.Second
            words.any { it in firstWords } -> SongChoiceAnswer.First
            else -> SongChoiceAnswer.Unknown
        }
    }

    private companion object {
        val noWords = setOf("no", "nope", "neither", "none", "cancel", "stop", "nothing")
        val secondWords = setOf("second", "2", "two", "latter", "other")
        val firstWords = setOf("first", "1", "one", "former", "yes", "yeah", "yep")
    }
}
