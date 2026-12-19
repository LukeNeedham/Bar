package com.lukeneedham.bar.nav

import com.lukeneedham.bar.voice.VoiceMode
import com.lukeneedham.bar.voice.VoiceSessionState

/** Everything the bar shows. [results] is null in the default bar, and the matching apps while searching. */
data class NavBarState(
    /** The recent apps other than the one on screen, shown in grey scale in the default bar. */
    val apps: List<NavBarApp> = emptyList(),
    val results: List<NavBarApp>? = null,
    /** Whether the first of [results] is the best match, the one the search panel's icon key opens: it sits on a lighter plate. */
    val markFirst: Boolean = false,
    val voice: VoiceSessionState = VoiceSessionState.Idle,
    /** Which kind of voice input [voice] is of. */
    val mode: VoiceMode = VoiceMode.Command,
    /** The dictation mic beside the circle: there while a keyboard is up over a field that can be typed into, and while dictating. */
    val dictationMic: Boolean = false,
    val callOngoing: Boolean = false,
) {
    val searching: Boolean get() = results != null
}
