package com.lukeneedham.bar.voice.platform

import android.app.AlarmManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.AlarmClock
import com.lukeneedham.bar.voice.bike.ClockLauncher
import com.lukeneedham.common.logger.Logger
import kotlinx.datetime.LocalDateTime

/** Hands timers and alarms to whichever clock app the phone has, through the standard [AlarmClock] intents. */
class AndroidClockLauncher(private val context: Context) : ClockLauncher {

    override fun setTimer(seconds: Int): Boolean = start(
        Intent(AlarmClock.ACTION_SET_TIMER)
            .putExtra(AlarmClock.EXTRA_LENGTH, seconds)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true),
    )

    override fun setAlarm(hour: Int, minute: Int): Boolean = start(
        Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, hour)
            .putExtra(AlarmClock.EXTRA_MINUTES, minute)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true),
    )

    override fun cancelTimer(): Boolean {
        // Dismissing a timer needs Android 8
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return start(Intent(AlarmClock.ACTION_DISMISS_TIMER))
    }

    override fun nextAlarm(): LocalDateTime? {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return null
        val millis = manager.nextAlarmClock?.triggerTime ?: return null
        val at = java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(millis), java.time.ZoneId.systemDefault())
        return LocalDateTime(at.year, at.monthValue, at.dayOfMonth, at.hour, at.minute)
    }

    override fun showAlarms(): Boolean = start(Intent(AlarmClock.ACTION_SHOW_ALARMS))

    override fun cancelAlarm(): Boolean = start(
        Intent(AlarmClock.ACTION_DISMISS_ALARM)
            .putExtra(AlarmClock.EXTRA_ALARM_SEARCH_MODE, AlarmClock.ALARM_SEARCH_MODE_NEXT),
    )

    private fun start(intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        Logger.e("No clock app for ${intent.action}", e, tag = "BikeMode")
        false
    } catch (e: SecurityException) {
        Logger.e("The clock app refused ${intent.action}", e, tag = "BikeMode")
        false
    }
}
