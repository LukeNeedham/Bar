package com.lukeneedham.bar.voice.ui

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime

/** A time as the conversation pages show it, in the time zone of the phone, like `2026-12-15 14:05`. */
object ChatTimeText {

    @OptIn(ExperimentalTime::class)
    fun format(epochMs: Long, zone: TimeZone = TimeZone.currentSystemDefault()): String {
        val time = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(zone)
        return "${time.year}-${pad(time.monthNumber)}-${pad(time.dayOfMonth)} ${pad(time.hour)}:${pad(time.minute)}"
    }

    private fun pad(value: Int) = value.toString().padStart(2, '0')
}
