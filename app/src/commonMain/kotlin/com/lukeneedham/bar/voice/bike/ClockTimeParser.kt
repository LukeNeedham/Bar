package com.lukeneedham.bar.voice.bike

/**
 * Reads a time of day from the words of a transcript: "7:30", "seven thirty pm", "half past seven", "quarter to eight",
 * "ten past 6 in the evening", "730", "noon", "midnight", "7 o'clock".
 */
internal object ClockTimeParser {

    fun parse(text: String): SpokenTime? {
        var words = text.replace('-', ' ').split(' ').filter { it.isNotEmpty() && it != "oclock" && it != "o'clock" }
        var isPm: Boolean? = null

        val periodWords = periods.entries.firstOrNull { words.endsWith(it.key) }
        if (periodWords != null) {
            isPm = periodWords.value
            words = words.dropLast(periodWords.key.size)
        } else {
            // "7pm", "7:30am"
            val last = words.lastOrNull()
            val suffix = last?.takeIf { it.length > 2 }?.takeLast(2)
            if (suffix == "am" || suffix == "pm") {
                isPm = suffix == "pm"
                words = words.dropLast(1) + last.dropLast(2)
            }
        }
        if (words.isEmpty()) return null
        if (words == listOf("noon")) return SpokenTime(12, 0, isAmbiguous = false)
        if (words == listOf("midnight")) return SpokenTime(0, 0, isAmbiguous = false)

        val split = words.indexOfFirst { it == "past" || it == "to" }
        return if (split >= 0) pastOrTo(words, split, isPm) else plain(words, isPm)
    }

    /** "half past seven", "quarter to eight", "twenty five to 9" */
    private fun pastOrTo(words: List<String>, split: Int, isPm: Boolean?): SpokenTime? {
        val minutes = minutesBefore(words.subList(0, split)) ?: return null
        val hour = whole(words.subList(split + 1, words.size))?.takeIf { it in 0..23 } ?: return null
        return if (words[split] == "past") build(hour, minutes, isPm) else build(hour, -minutes, isPm)
    }

    private fun minutesBefore(words: List<String>): Int? {
        if (words == listOf("half")) return 30
        if (words == listOf("quarter") || words == listOf("a", "quarter")) return 15
        return whole(words)?.takeIf { it in 1..59 }
    }

    /** "7", "7:30", "730", "seven thirty", "seven oh five" */
    private fun plain(words: List<String>, isPm: Boolean?): SpokenTime? {
        val first = words[0]
        clock.matchEntire(first)?.let { match ->
            if (words.size != 1) return null
            return validated(match.groupValues[1].toInt(), match.groupValues[2].toInt(), isPm)
        }
        if (words.size == 1 && first.length in 3..4 && first.all { it.isDigit() }) {
            return validated(first.dropLast(2).toInt(), first.takeLast(2).toInt(), isPm)
        }
        val hour = SpokenNumbers.read(words, 0) ?: return null
        val rest = words.subList(hour.next, words.size)
        val minute = when {
            rest.isEmpty() -> 0
            rest[0] == "oh" || rest[0] == "zero" -> whole(rest.drop(1))?.takeIf { it in 1..9 }
            else -> whole(rest)
        } ?: return null
        return validated(hour.value, minute, isPm)
    }

    private fun validated(hour: Int, minute: Int, isPm: Boolean?): SpokenTime? {
        if (hour !in 0..23 || minute !in 0..59) return null
        return build(hour, minute, isPm)
    }

    /** [minute] is negative for "to": the hour before it. */
    private fun build(hour: Int, minute: Int, isPm: Boolean?): SpokenTime {
        val shift = if (minute < 0) -1 else 0
        val minuteOfHour = (minute + 60) % 60
        return when {
            hour in 1..12 && isPm != null -> {
                val twelve = (hour + shift + 12) % 12
                SpokenTime(twelve + if (isPm) 12 else 0, minuteOfHour, isAmbiguous = false)
            }
            hour in 1..12 -> SpokenTime((hour + shift + 12) % 12, minuteOfHour, isAmbiguous = true)
            else -> SpokenTime((hour + shift + 24) % 24, minuteOfHour, isAmbiguous = false)
        }
    }

    /** All of [words] as one number, or null. */
    private fun whole(words: List<String>): Int? {
        if (words.isEmpty()) return null
        val number = SpokenNumbers.read(words, 0) ?: return null
        return number.value.takeIf { number.next == words.size }
    }

    private fun List<String>.endsWith(suffix: List<String>) = size > suffix.size && takeLast(suffix.size) == suffix

    private val clock = Regex("(\\d{1,2}):(\\d{2})")

    private val periods = mapOf(
        listOf("am") to false,
        listOf("pm") to true,
        listOf("in", "the", "morning") to false,
        listOf("in", "the", "afternoon") to true,
        listOf("in", "the", "evening") to true,
        listOf("at", "night") to true,
    )
}
