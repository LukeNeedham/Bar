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

/** What a touch on the bar does. */
class NavBarCallbacks(
    val onCircleTap: () -> Unit = {},
    val onCircleLongPress: () -> Unit = {},
    val onCall: () -> Unit = {},
    val onApp: (RecentApps.App) -> Unit = {},
    /** Long press of an app icon: the app, and the left edge of the icon on screen, which the menu lines up with. */
    val onAppLongPress: (RecentApps.App, Int) -> Unit = { _, _ -> },
    val onResult: (RecentApps.App) -> Unit = {},
    val onResultLongPress: (RecentApps.App, Int) -> Unit = { _, _ -> },
)
