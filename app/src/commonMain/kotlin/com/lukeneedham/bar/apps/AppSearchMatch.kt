package com.lukeneedham.bar.apps

import com.lukeneedham.bar.nicknames.NicknameText

/** Whether an app of the list fits the search of the apps page: what was typed (by its name or any of its nicknames) and the visibility filter. */
object AppSearchMatch {

    /** True for a blank [query] (with the app passing the [filter]); otherwise when the name or a nickname contains it, ignoring case and the spaces around it. */
    fun matches(app: AppItem, query: String, filter: AppVisibilityFilter = AppVisibilityFilter.All): Boolean {
        val passesFilter = when (filter) {
            AppVisibilityFilter.All -> true
            AppVisibilityFilter.Shown -> !app.isHidden
            AppVisibilityFilter.Hidden -> app.isHidden
        }
        if (!passesFilter) return false
        val typed = query.trim()
        if (typed.isEmpty()) return true
        return app.label.contains(typed, ignoreCase = true) ||
            NicknameText.split(app.nicknames).any { it.contains(typed, ignoreCase = true) }
    }
}
