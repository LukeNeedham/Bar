package com.lukeneedham.bar.apps

import com.lukeneedham.bar.nicknames.NicknameText

/** Whether an app of the list fits what was typed in the search of the apps page: by its name or any of its nicknames. */
object AppSearchMatch {

    /** True for a blank [query]; otherwise when the name or a nickname contains it, ignoring case and the spaces around it. */
    fun matches(app: AppItem, query: String): Boolean {
        val typed = query.trim()
        if (typed.isEmpty()) return true
        return app.label.contains(typed, ignoreCase = true) ||
            NicknameText.split(app.nicknames).any { it.contains(typed, ignoreCase = true) }
    }
}
