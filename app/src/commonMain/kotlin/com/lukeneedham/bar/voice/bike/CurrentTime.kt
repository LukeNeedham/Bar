package com.lukeneedham.bar.voice.bike

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** The local date and time on the phone. */
interface CurrentTime {
    fun now(): LocalDateTime
}

class SystemCurrentTime : CurrentTime {
    @OptIn(ExperimentalTime::class)
    override fun now(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
}

/** The time as it is said out loud on a 12 hour clock without am or pm: 1:22, 12:05. */
internal fun LocalTime.spoken(): String {
    val hour = (hour % 12).let { if (it == 0) 12 else it }
    return "$hour:${minute.toString().padStart(2, '0')}"
}

/** The date as it is said out loud: 12th of November. */
internal fun LocalDate.spoken(): String = "${day.ordinal()} of ${month.name.capitalised()}"

/** The weekday as it is said out loud: Monday. */
internal fun DayOfWeek.spoken(): String = name.capitalised()

private fun String.capitalised(): String = lowercase().replaceFirstChar { it.uppercase() }

private fun Int.ordinal(): String {
    val suffix = if (this % 100 in 11..13) "th" else when (this % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$this$suffix"
}
