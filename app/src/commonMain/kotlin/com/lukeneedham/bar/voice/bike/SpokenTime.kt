package com.lukeneedham.bar.voice.bike

import kotlinx.datetime.LocalTime

/**
 * A time of day as it was said. Without "am" or "pm" ([isAmbiguous]) [hour] is 0..11 and means that hour in the morning or in the evening;
 * otherwise it is the hour on a 24 hour clock.
 */
data class SpokenTime(val hour: Int, val minute: Int, val isAmbiguous: Boolean) {

    /** The next time on the clock that this is, counted from [now]: "7" at 13:22 is 19:00, at 6:00 it is 7:00. */
    fun resolve(now: LocalTime): LocalTime {
        if (!isAmbiguous) return LocalTime(hour, minute)
        val morning = LocalTime(hour, minute)
        val evening = LocalTime(hour + 12, minute)
        return when {
            now < morning -> morning
            now < evening -> evening
            else -> morning
        }
    }
}
