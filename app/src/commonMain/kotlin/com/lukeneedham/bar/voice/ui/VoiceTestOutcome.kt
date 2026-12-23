package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.IntentTrace
import com.lukeneedham.bar.voice.songs.SongRankingReport

/** What the last listening of the voice test page came to. */
sealed interface VoiceTestOutcome {
    /** Nothing has been said yet. */
    data object None : VoiceTestOutcome

    /** The recognizer returned no text. */
    data object NothingHeard : VoiceTestOutcome

    /** The text that was heard, and how it was understood. [parameters] are the filled-in parameters of the command, and [ranking] is how a song to play was searched and ranked (null for any other command). */
    data class Heard(val trace: IntentTrace, val parameters: List<Pair<String, String>>, val ranking: SongRankingReport? = null) : VoiceTestOutcome
}
