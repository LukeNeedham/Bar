package com.lukeneedham.bar.voice.bike

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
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

/** The time as it is said out loud with am or pm: 7:30 AM. */
internal fun LocalTime.spokenWithPeriod(): String = "${spoken()} ${if (hour < 12) "AM" else "PM"}"

/** When something happens, as it is said out loud at [now]: 7:30 AM, 7:30 AM tomorrow, 7:30 AM on Monday. */
internal fun LocalDateTime.spokenFrom(now: LocalDateTime): String {
    val clock = time.spokenWithPeriod()
    return when (date) {
        now.date -> clock
        now.date.plus(1, DateTimeUnit.DAY) -> "$clock tomorrow"
        else -> "$clock on ${date.dayOfWeek.spoken()}"
    }
}

/** A length of time as it is said out loud: 5 minutes, 1 hour and 30 minutes. */
internal fun Int.spokenDuration(): String {
    val parts = listOf(this / 3600 to "hour", this % 3600 / 60 to "minute", this % 60 to "second")
        .filter { it.first > 0 }
        .map { (count, unit) -> "$count $unit${if (count == 1) "" else "s"}" }
    return if (parts.size <= 1) parts.joinToString() else parts.dropLast(1).joinToString(", ") + " and " + parts.last()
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
