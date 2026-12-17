package com.lukeneedham.bar.voice.bike

import kotlinx.datetime.LocalDateTime

/** The clock app of the phone, which owns the timers and alarms. Each call returns false when the clock app could not do it. */
interface ClockLauncher {
    /** Starts a timer of [seconds] (1 to 86400) and leaves the clock app closed. */
    fun setTimer(seconds: Int): Boolean

    /** Sets an alarm for the next [hour] (0 to 23) and [minute] on the clock, and leaves the clock app closed. */
    fun setAlarm(hour: Int, minute: Int): Boolean

    /** Cancels the timer that is running or ringing. */
    fun cancelTimer(): Boolean

    /** When the next alarm that is switched on will ring, or null when there is none. Android shares only the next one, not the whole list. */
    fun nextAlarm(): LocalDateTime?

    /** Opens the list of alarms in the clock app. */
    fun showAlarms(): Boolean

    /** Cancels the next alarm. */
    fun cancelAlarm(): Boolean
}
