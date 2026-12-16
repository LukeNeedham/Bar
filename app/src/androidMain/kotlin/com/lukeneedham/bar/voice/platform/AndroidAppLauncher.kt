package com.lukeneedham.bar.voice.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import com.lukeneedham.bar.voice.bike.AppLauncher
import com.lukeneedham.common.logger.Logger

class AndroidAppLauncher(private val context: Context) : AppLauncher {

    override fun open(name: String): String? {
        val wanted = normalize(name)
        if (wanted.isEmpty()) return null
        val packages = context.packageManager
        val apps = packages
            .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .map { it to it.loadLabel(packages).toString() }
        val match = best(apps, wanted) ?: return null
        val intent = packages.getLaunchIntentForPackage(match.first.activityInfo.packageName) ?: return null
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            match.second
        } catch (e: ActivityNotFoundException) {
            Logger.e("Could not open ${match.second}", e, tag = "BikeMode")
            null
        }
    }

    /** An exact name first, then a name that starts with the words, then one that contains them; the shortest name wins a tie. */
    private fun best(apps: List<Pair<ResolveInfo, String>>, wanted: String): Pair<ResolveInfo, String>? {
        val named = apps.map { it to normalize(it.second) }
        return named.firstOrNull { it.second == wanted }?.first
            ?: named.filter { it.second.startsWith(wanted) }.minByOrNull { it.second.length }?.first
            ?: named.filter { it.second.contains(wanted) }.minByOrNull { it.second.length }?.first
    }

    private fun normalize(text: String) = text.lowercase().filter { it.isLetterOrDigit() || it == ' ' }.trim()
}
