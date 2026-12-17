package com.lukeneedham.bar.voice.bike

/** A number read from the words of a transcript, and the index of the first word after it. */
internal data class NumberRead(val value: Int, val next: Int)

/** Reads the numbers of a transcript, which may be digits ("25") or words ("seven", "twenty five"). */
internal object SpokenNumbers {

    private val ones = listOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
        "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen",
    ).withIndex().associate { it.value to it.index }

    private val tens = listOf("twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")
        .withIndex().associate { it.value to (it.index + 2) * 10 }

    fun read(words: List<String>, index: Int): NumberRead? {
        val word = words.getOrNull(index) ?: return null
        if (word.isNotEmpty() && word.all { it.isDigit() }) {
            return word.toIntOrNull()?.let { NumberRead(it, index + 1) }
        }
        ones[word]?.let { return NumberRead(it, index + 1) }
        val ten = tens[word] ?: return null
        val unit = words.getOrNull(index + 1)?.let { ones[it] }
        return if (unit != null && unit in 1..9) NumberRead(ten + unit, index + 2) else NumberRead(ten, index + 1)
    }
}
