package com.lukeneedham.bar.voice.bike

/** The clock app of the phone, which owns the timers and alarms. Each call returns false when the clock app could not do it. */
interface ClockLauncher {
    /** Starts a timer of [seconds] (1 to 86400) and leaves the clock app closed. */
    fun setTimer(seconds: Int): Boolean

    /** Sets an alarm for the next [hour] (0 to 23) and [minute] on the clock, and leaves the clock app closed. */
    fun setAlarm(hour: Int, minute: Int): Boolean

    /** Cancels the timer that is running or ringing. */
    fun cancelTimer(): Boolean

    /** Cancels the next alarm. */
    fun cancelAlarm(): Boolean
}
