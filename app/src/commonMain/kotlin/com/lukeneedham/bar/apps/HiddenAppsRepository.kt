package com.lukeneedham.bar.apps

import kotlinx.coroutines.flow.Flow

/** Which apps Bar leaves out of the bar and the search. */
interface HiddenAppsRepository {
    /** The package names of the hidden apps. Emits again on every change. */
    val hidden: Flow<Set<String>>

    /** Hides the app [packageName], or shows it again. */
    suspend fun setHidden(packageName: String, isHidden: Boolean)
}
