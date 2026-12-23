package com.lukeneedham.bar.nav

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import com.lukeneedham.bar.MainActivity
import com.lukeneedham.common.logger.Logger

/** Works out which apps the user has recently had open, from the system's usage events. */
object RecentApps {

    class App(val packageName: String, val label: String, val icon: Drawable)

    /** The app on screen now (null on the home screen, or when there is nothing to go on), and the recent apps other than it. */
    class Recents(val current: App?, val others: List<App>)

    /**
     * The app on screen now, and up to [limit] of the most recently used apps from the last day, most recent first, not
     * counting the one on screen. Bar itself counts like any other app, so its settings are one tap away. Android gives no list of running apps to ordinary apps, so this is built from usage events
     * (needs usage access). Runs off the main thread. A launcher on screen means the home screen, so there is no current app.
     */
    fun load(context: Context, limit: Int): Recents {
        if (!UsageAccess.isGranted(context)) return Recents(null, emptyList())
        val packages = context.packageManager
        val usage = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events = usage.queryEvents(now - windowMs, now)
        val lastUsed = HashMap<String, Long>()
        // The activities of each app that have been started and not yet destroyed. Swiping an app away in the system's
        // recents finishes them all, so an app with none left is no longer open, and is left out until it is opened again.
        val liveActivities = HashMap<String, MutableSet<String>>()
        // The activities now resumed (on screen), and when each app's was resumed. The app on screen is the latest of them, which is
        // not always the one that last paused: a pause can be reported after the next app has resumed.
        val resumedActivities = HashMap<String, MutableSet<String>>()
        val resumedAt = HashMap<String, Long>()
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val type = event.eventType
            if (type != UsageEvents.Event.ACTIVITY_RESUMED &&
                type != UsageEvents.Event.ACTIVITY_PAUSED &&
                type != activityStopped &&
                type != activityDestroyed
            ) continue
            // Only Bar's settings page counts as using Bar. Its bar overlay is not an activity, and the microphone permission
            // popup of Bike Mode is not Bar being opened, so neither makes Bar a recent app.
            if (event.packageName == context.packageName && event.className != MainActivity::class.java.name) continue
            val live = liveActivities.getOrPut(event.packageName) { HashSet() }
            val activity = event.className.orEmpty()
            if (type == activityDestroyed) live.remove(activity) else live.add(activity)
            if (type == UsageEvents.Event.ACTIVITY_RESUMED || type == UsageEvents.Event.ACTIVITY_PAUSED) {
                lastUsed[event.packageName] = maxOf(lastUsed[event.packageName] ?: 0L, event.timeStamp)
            }
            val resumed = resumedActivities.getOrPut(event.packageName) { HashSet() }
            when (type) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    resumed.add(activity)
                    resumedAt[event.packageName] = event.timeStamp
                }
                else -> resumed.remove(activity)
            }
        }
        val closed = lastUsed.keys.filter { liveActivities[it].isNullOrEmpty() }
        if (closed.isNotEmpty()) Logger.d("recent apps: left out closed apps $closed")
        lastUsed.keys.removeAll(closed.toSet())
        val launchers = packages
            .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)
            .map { it.activityInfo.packageName }
            .toSet()
        val onScreen = resumedAt.filter { it.key in lastUsed && resumedActivities[it.key].orEmpty().isNotEmpty() }
        // Between two apps nothing is resumed: then the one that last paused is the best guess.
        val currentPackage = onScreen.entries.maxByOrNull { it.value }?.key
            ?: lastUsed.entries.maxByOrNull { it.value }?.key
        val current = currentPackage?.takeIf { it !in launchers }?.let { appOf(packages, it) }
        val others = lastUsed.entries
            .filter { it.key !in launchers && it.key != currentPackage }
            .sortedByDescending { it.value }
            .asSequence()
            .mapNotNull { appOf(packages, it.key) }
            .take(limit)
            .toList()
        return Recents(current, others)
    }

    /** [pkg] as an [App], or null if it cannot be opened from the bar. */
    private fun appOf(packages: PackageManager, pkg: String): App? {
        if (packages.getLaunchIntentForPackage(pkg) == null) return null
        return try {
            val info = packages.getApplicationInfo(pkg, 0)
            App(pkg, packages.getApplicationLabel(info).toString(), packages.getApplicationIcon(info))
        } catch (e: Exception) {
            null
        }
    }

    /** Opens [app], bringing its task forward if it is already running. */
    fun launch(context: Context, app: App) {
        val intent = context.packageManager.getLaunchIntentForPackage(app.packageName) ?: return
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    // Usage event types that are not in the public API before Android 10; the system reports them either way.
    private const val activityStopped = 23
    private const val activityDestroyed = 24

    private const val windowMs = 24L * 60 * 60 * 1000
}
