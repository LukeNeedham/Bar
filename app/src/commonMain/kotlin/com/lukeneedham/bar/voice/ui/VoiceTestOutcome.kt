package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.CommandStage
import com.lukeneedham.bar.voice.bike.IntentTrace
import com.lukeneedham.bar.voice.bike.RunReport
import com.lukeneedham.bar.voice.songs.SongRankingReport
import com.lukeneedham.bar.voice.whisper.SpeechChoice

/** What the last listening of the voice test page came to. */
sealed interface VoiceTestOutcome {
    /** Nothing has been said yet. */
    data object None : VoiceTestOutcome

    /** The engine worked and heard nothing. */
    data class NothingHeard(val choice: SpeechChoice, val model: String?) : VoiceTestOutcome

    /** The chosen engine could not do it, and no other was tried: [reason] says why (no key, offline, an error answer). */
    data class Failed(val choice: SpeechChoice, val model: String?, val reason: String) : VoiceTestOutcome

    /** The text that [choice] (with [model]) heard, or that was typed ([choice] null), and how it was understood. [parameters] are the filled-in parameters of the command, and [ranking] is how a song to play was searched and ranked (null for any other command). */
    data class Heard(
        val choice: SpeechChoice?,
        val model: String?,
        val trace: IntentTrace,
        val parameters: List<Pair<String, String>>,
        val ranking: SongRankingReport? = null,
        /** What came of carrying the command out; null while it has not been, or when the switch was off. */
        val run: RunReport? = null,
        /** The later stages of a command with more than one part (the item of a wishlist item, then the answer), each with what was heard for it. */
        val stages: List<StageRun> = emptyList(),
    ) : VoiceTestOutcome {
        /** The stage that waits for a listening of its own, if the last report left one. */
        val nextStage: CommandStage?
            get() = ((stages.lastOrNull()?.report ?: run) as? RunReport.Ran)?.nextStage
    }
}
