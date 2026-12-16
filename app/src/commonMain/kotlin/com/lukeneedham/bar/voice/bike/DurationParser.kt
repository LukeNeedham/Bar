package com.lukeneedham.bar.voice.bike

import kotlin.math.roundToInt

/**
 * Reads how long a timer is from the words of a transcript: "5 minutes", "ninety seconds", "an hour and a half",
 * "half an hour", "one hour 30 minutes", "10-minute".
 */
internal object DurationParser {

    const val maxSeconds = 24 * 60 * 60

    /** The length in seconds, or null when the words are not a duration (or are longer than a day, or nothing). */
    fun parse(text: String): Int? {
        val words = text.replace('-', ' ').split(' ').filter { it.isNotEmpty() }
        var total = 0.0
        var lastUnit: Int? = null
        var terms = 0
        var index = 0
        while (index < words.size) {
            if (words[index] == "and") {
                if (terms == 0) return null
                index++
                continue
            }
            val quantity = readQuantity(words, index) ?: return null
            val unit = words.getOrNull(quantity.next)?.let { unitSeconds(it) }
            if (unit != null) {
                total += quantity.value * unit
                lastUnit = unit
                index = quantity.next + 1
            } else if (quantity.value < 1.0 && lastUnit != null) {
                // "an hour and a half": the half is of the unit before it
                total += quantity.value * lastUnit
                index = quantity.next
            } else {
                return null
            }
            terms++
        }
        val seconds = total.roundToInt()
        return seconds.takeIf { it in 1..maxSeconds }
    }

    private class Quantity(val value: Double, val next: Int)

    private fun readQuantity(words: List<String>, start: Int): Quantity? {
        var index = start
        if (words[index] in articles && words.getOrNull(index + 1) in fractions) index++
        fractions[words[index]]?.let { fraction ->
            index++
            if (words.getOrNull(index) == "of") index++
            if (words.getOrNull(index) in articles) index++
            return Quantity(fraction, index)
        }
        if (words[index] in articles) return Quantity(1.0, index + 1)
        val number = SpokenNumbers.read(words, index) ?: return null
        var value = number.value.toDouble()
        var next = number.next
        // "two and a half hours"
        if (words.getOrNull(next) == "and") {
            var fractionIndex = next + 1
            if (words.getOrNull(fractionIndex) in articles) fractionIndex++
            val fraction = words.getOrNull(fractionIndex)?.let { fractions[it] }
            if (fraction != null && words.getOrNull(fractionIndex + 1)?.let { unitSeconds(it) } != null) {
                value += fraction
                next = fractionIndex + 1
            }
        }
        return Quantity(value, next)
    }

    private fun unitSeconds(word: String): Int? = when (word) {
        "second", "seconds", "sec", "secs" -> 1
        "minute", "minutes", "min", "mins" -> 60
        "hour", "hours", "hr", "hrs" -> 60 * 60
        else -> null
    }

    private val articles = setOf("a", "an")
    private val fractions = mapOf("half" to 0.5, "quarter" to 0.25)
}
