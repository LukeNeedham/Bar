package com.lukeneedham.bar.nav

import android.content.Context
import android.content.Intent
import java.util.Locale

/** Finds an installed app by the name typed so far. */
class AppSearch(private val apps: List<RecentApps.App>) {

    /** The apps whose name starts with [query] first, then those with a word starting with it, then those containing it. */
    fun find(query: String): List<RecentApps.App> {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) return emptyList()
        return apps
            .mapNotNull { app ->
                val name = app.label.lowercase(Locale.getDefault())
                val rank = when {
                    name.startsWith(q) -> 0
                    name.split(' ', '-', '.').any { it.startsWith(q) } -> 1
                    name.contains(q) -> 2
                    else -> return@mapNotNull null
                }
                rank to app
            }
            .sortedWith(compareBy({ it.first }, { it.second.label.lowercase(Locale.getDefault()) }))
            .map { it.second }
    }

    companion object {
        /** Every app that has a launcher icon, except Bar itself. Runs off the main thread. */
        fun load(context: Context): AppSearch {
            val packages = context.packageManager
            val launchable = packages.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            val apps = launchable
                .map { it.activityInfo.packageName to it }
                .filter { it.first != context.packageName }
                .distinctBy { it.first }
                .map { (pkg, info) -> RecentApps.App(pkg, info.loadLabel(packages).toString(), info.loadIcon(packages)) }
            return AppSearch(apps)
        }
    }
}
