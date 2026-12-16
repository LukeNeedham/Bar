package com.lukeneedham.bar.nav

import android.content.Context
import android.content.Intent
import com.lukeneedham.bar.nicknames.NicknameText
import java.text.Normalizer

/**
 * Finds an installed app by the name typed so far, in the way of the KISS launcher: both are normalised (accents and dashes
 * dropped), each app name is scored with [NameMatch], apps that do not match are left out, and the best score comes first.
 */
class AppSearch(apps: List<RecentApps.App>) {

    private class Entry(val app: RecentApps.App, val name: IntArray)

    private val entries = apps.map { Entry(it, normalize(it.label)) }

    /**
     * The apps that match [query], best match first, ties by name. Nothing for a query that normalises to nothing. An app's
     * nicknames ([nicknames]: the text typed for each package) are second names for it: the best score of its names counts.
     */
    fun find(query: String, nicknames: Map<String, String>): List<RecentApps.App> {
        val pattern = normalize(query)
        if (pattern.isEmpty()) return emptyList()
        val matcher = NameMatch(pattern)
        return entries
            .mapNotNull { entry ->
                val names = listOf(entry.name) + NicknameText.split(nicknames[entry.app.packageName]).map { normalize(it) }
                names.mapNotNull { matcher.score(it) }.maxOrNull()?.let { entry to it }
            }
            .sortedWith(compareByDescending<Pair<Entry, Int>> { it.second }.thenBy { it.first.app.label.lowercase() })
            .map { it.first.app }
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

        /** The name or query as plain letters: accents, other combining marks and dashes are dropped. */
        private fun normalize(input: CharSequence): IntArray {
            val out = ArrayList<Int>(input.length)
            val decomposed = Normalizer.normalize(input, Normalizer.Form.NFKD)
            var i = 0
            while (i < decomposed.length) {
                val codePoint = decomposed.codePointAt(i)
                i += Character.charCount(codePoint)
                when (Character.getType(codePoint)) {
                    Character.NON_SPACING_MARK.toInt(),
                    Character.COMBINING_SPACING_MARK.toInt(),
                    Character.DASH_PUNCTUATION.toInt(),
                    -> Unit
                    else -> out.add(codePoint)
                }
            }
            return out.toIntArray()
        }
    }
}
