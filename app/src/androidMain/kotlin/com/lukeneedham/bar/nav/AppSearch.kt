package com.lukeneedham.bar.nav

import android.content.Context
import android.content.Intent
import java.text.Normalizer

/**
 * Finds an installed app by the name typed so far, the way the KISS launcher does: both are normalised (accents and dashes
 * dropped), each app name is scored with [FuzzyScore], apps that do not match are left out, and the best score comes first.
 */
class AppSearch(apps: List<RecentApps.App>) {

    private class Entry(val app: RecentApps.App, val name: IntArray)

    private val entries = apps.map { Entry(it, normalize(it.label)) }

    /** The apps that match [query], best match first, ties by name. Nothing for a query that normalises to nothing. */
    fun find(query: String): List<RecentApps.App> {
        val pattern = normalize(query)
        if (pattern.isEmpty()) return emptyList()
        val fuzzy = FuzzyScore(pattern)
        return entries
            .mapNotNull { entry -> fuzzy.match(entry.name)?.let { entry to it } }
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

        /** KISS's `StringNormalizer.normalizeWithResult(input, false)`: accents, other combining marks and dashes are dropped. */
        private fun normalize(input: CharSequence): IntArray {
            val out = ArrayList<Int>(input.length)
            var i = 0
            while (i < input.length) {
                val codePoint = Character.codePointAt(input, i)
                if (codePoint <= 'z'.code) {
                    if (codePoint != '-'.code) out.add(codePoint)
                } else {
                    val decomposed = Normalizer.normalize(String(Character.toChars(codePoint)), Normalizer.Form.NFKD)
                    var offset = 0
                    while (offset < decomposed.length) {
                        val part = decomposed.codePointAt(offset)
                        when (Character.getType(part)) {
                            Character.NON_SPACING_MARK.toInt(),
                            Character.COMBINING_SPACING_MARK.toInt(),
                            Character.DASH_PUNCTUATION.toInt(),
                            -> Unit
                            else -> out.add(part)
                        }
                        offset += Character.charCount(part)
                    }
                }
                i += Character.charCount(codePoint)
            }
            return out.toIntArray()
        }
    }
}
