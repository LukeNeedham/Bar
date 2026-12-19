package com.lukeneedham.bar.nav

import com.lukeneedham.bar.voice.VoiceSessionState

/** Everything the bar shows. [results] is null in the default bar, and the matching apps while searching. */
data class NavBarState(
    /** The recent apps other than the one on screen, shown in grey scale in the default bar. */
    val apps: List<RecentApps.App> = emptyList(),
    val results: List<RecentApps.App>? = null,
    /** Whether the first of [results] is the best match, the one the search panel's icon key opens: it sits on a lighter plate. */
    val markFirst: Boolean = false,
    val voice: VoiceSessionState = VoiceSessionState.Idle,
    val callOngoing: Boolean = false,
) {
    val searching: Boolean get() = results != null
}
