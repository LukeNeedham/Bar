package com.lukeneedham.bar.nav

import com.lukeneedham.bar.voice.VoiceSessionState

/** Everything the bar shows. [results] is null in the default bar, and the matching apps while searching. */
data class NavBarState(
    /** The recent apps other than the one on screen, shown in grey scale in the default bar. */
    val apps: List<NavBarApp> = emptyList(),
    val results: List<NavBarApp>? = null,
    /** Whether the first of [results] is the best match, the one the search panel's icon key opens: it sits on a lighter plate. */
    val markFirst: Boolean = false,
    val voice: VoiceSessionState = VoiceSessionState.Idle,
    /**
     * The mic beside the circle, which starts dictation and stops any voice input that is going: there while a keyboard is up over a field that
     * can be typed into, and while the phone listens. It is red while listening. The circle itself never changes colour.
     */
    val mic: Boolean = false,
    val callOngoing: Boolean = false,
    /** What Bike Mode would say aloud, written over the apps: the bar never speaks. Null when there is nothing to show. */
    val caption: String? = null,
) {
    val searching: Boolean get() = results != null
}
