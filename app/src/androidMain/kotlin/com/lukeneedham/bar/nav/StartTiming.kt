package com.lukeneedham.bar.nav

import android.os.Build
import android.os.SystemClock
import com.lukeneedham.bar.BuildConfig
import com.lukeneedham.common.logger.Logger

/**
 * Debug-only timing of the start of the bar: from the service connecting to the first frame of the bar drawn and the recent apps in.
 * Does nothing in a release build. Marks are named points in time since [begin]; the first mark of a name wins. One line with the gaps
 * is logged once the first frame is out and the recent apps have arrived. Safe from any thread.
 */
object StartTiming {

    private val lock = Any()
    private val marks = LinkedHashMap<String, Long>()
    private var startedAt = 0L
    private var reported = false
    private val costsLogged = mutableSetOf<String>()

    /** Starts a new run, when the service connects. */
    fun begin() {
        if (!BuildConfig.DEBUG) return
        synchronized(lock) {
            marks.clear()
            reported = false
            costsLogged.clear()
            startedAt = SystemClock.elapsedRealtime()
            marks[connected] = startedAt
        }
    }

    /** Whether [name] has been reached in this run. */
    fun has(name: String): Boolean = synchronized(lock) { name in marks }

    /** Marks [name] as reached now, unless it has been already. */
    fun mark(name: String) {
        if (!BuildConfig.DEBUG) return
        val line = synchronized(lock) {
            if (startedAt == 0L || reported || name in marks) return
            marks[name] = SystemClock.elapsedRealtime()
            reportIfDone()
        }
        if (line != null) Logger.i(line, tag = tag)
    }

    /** Runs [block] and logs how long it took, with when it started, in ms since [begin]. [what] says which thread it runs on. */
    inline fun <T> measure(name: String, what: String, block: () -> T): T {
        if (!BuildConfig.DEBUG) return block()
        val from = SystemClock.elapsedRealtime()
        val result = block()
        logCost(name, what, from, SystemClock.elapsedRealtime())
        return result
    }

    /**
     * Logs that [name], on [what], ran from [from] to [to] (both from [SystemClock.elapsedRealtime]). Only the first time in a run:
     * the apps are reloaded and the panel remade all the time after the start, and only the start is measured.
     */
    fun logCost(name: String, what: String, from: Long, to: Long) {
        if (!BuildConfig.DEBUG) return
        val start = synchronized(lock) { if (startedAt != 0L && costsLogged.add(name)) startedAt else 0L }
        if (start == 0L) return
        Logger.i("$name took ${to - from} ms on $what, from +${from - start} to +${to - start} ms since connected", tag = tag)
    }

    /** Called with [lock] held: the line to log once the first frame and the recent apps are both in, else null. */
    private fun reportIfDone(): String? {
        // The frame commit callback is from Android 10; before it the start of the first draw has to do.
        val frame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) frameCommitted else firstDraw
        if (frame !in marks || appsSet !in marks) return null
        reported = true
        var previous = startedAt
        val steps = marks.entries.sortedBy { it.value }.joinToString(" -> ") { (name, time) ->
            val step = "$name +${time - previous} (${time - startedAt})"
            previous = time
            step
        }
        val firstFrame = marks.getValue(frame) - startedAt
        val apps = marks.getValue(appsSet) - startedAt
        return "start timing, ms: +gap (since connected): $steps | first frame at $firstFrame, recent apps at $apps"
    }

    const val connected = "connected"
    const val syncStart = "syncStart"
    const val barCreateStart = "barCreateStart"
    const val barCreated = "barCreated"
    const val barAdded = "barAdded"
    const val syncDone = "syncDone"
    const val composed = "composed"
    const val firstDraw = "firstDraw"
    const val frameCommitted = "frameCommitted"
    const val appsLoaded = "appsLoaded"
    const val appsSet = "appsSet"
    private const val tag = "StartTiming"
}
