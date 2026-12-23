package com.lukeneedham.bar.voice.usage

import kotlin.math.roundToLong

/** The numbers of the usage card as plain text: no locale, no rounding surprises. */
object SpeechUsageFormatter {

    /** Minutes with one decimal: 192 s is "3.2". */
    fun minutes(seconds: Double): String = decimals(seconds / 60.0, 1)

    /** Dollars with four decimals under a cent's worth of precision, else two: "0.0021", "1.25". */
    fun dollars(usd: Double): String = if (usd < 1.0) decimals(usd, 4) else decimals(usd, 2)

    /** A count with a comma every three digits: 1234567 is "1,234,567". */
    fun count(value: Long): String {
        val digits = value.toString().reversed().chunked(3).joinToString(",")
        return digits.reversed()
    }

    private fun decimals(value: Double, places: Int): String {
        var factor = 1L
        repeat(places) { factor *= 10 }
        val scaled = (value * factor).roundToLong()
        val whole = scaled / factor
        val fraction = (scaled % factor).toString().padStart(places, '0')
        return "$whole.$fraction"
    }
}
