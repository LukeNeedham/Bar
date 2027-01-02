package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.songs.RandomSongPicker
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongMatch
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongSearch
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.delay

/**
 * Plays the song that was asked for: searches, ranks the candidates by how well they explain what was said and plays the best one. When
 * none stands out it asks "Did you mean A, or B?" and waits for the answer, as [VoiceMessageFlow] does for a voice message.
 *
 * With [asks] false (a command given silently) there is nobody to answer, so the best candidate is played instead of asking.
 */
class SongChoiceFlow(
    private val music: MusicController,
    private val speaker: Speaker,
    private val focus: AudioFocus,
    private val ranker: SongRanker,
    private val parser: SongChoiceParser,
    private val asks: Boolean = true,
    private val picker: RandomSongPicker? = null,
) {
    private var options: List<SongCandidate> = emptyList()

    /** Whether a question waits for the rider's answer. */
    val hasPending: Boolean get() = options.isNotEmpty()

    /** Searches [query] and plays the best match, or asks. The caller has given up the audio focus. */
    suspend fun play(query: String, kind: MusicKind = MusicKind.Any): PlayResult {
        discard()
        val found = when (val search = music.searchSongs(query, kind)) {
            SongSearch.NotConnected -> return PlayResult.NotConnected
            is SongSearch.Failed -> return PlayResult.Failed("The search failed: ${search.reason}")
            is SongSearch.Found -> search
        }
        val candidates = found.candidates
        return when (val match = ranker.match(query, candidates, found.taste)) {
            is SongMatch.Confident -> {
                Logger.i("Searched: $query. Plays: ${match.candidate.spoken}", tag = "BikeMode")
                music.play(match.candidate)
            }

            is SongMatch.Unsure -> {
                Logger.i("Searched: $query. Not sure: ${match.options.joinToString { it.spoken }}", tag = "BikeMode")
                if (asks) ask(match.options) else music.play(match.options.first())
            }

            SongMatch.None -> {
                Logger.w("Searched: $query. Nothing explains it, among ${candidates.size} results", tag = "BikeMode")
                PlayResult.Failed("Nothing in the ${candidates.size} results explains what was said")
            }
        }
    }

    /** Plays a song of the user's own listening, picked at random: "play anything". Nothing is searched. */
    suspend fun playAnything(): PlayResult {
        discard()
        val candidate = picker?.pick() ?: return PlayResult.Failed("Bar does not know what you listened to yet")
        Logger.i("Plays anything: ${candidate.spoken}", tag = "BikeMode")
        return music.play(candidate)
    }

    private suspend fun ask(candidates: List<SongCandidate>): PlayResult {
        if (candidates.size < 2) return music.play(candidates.first())
        options = candidates
        focus.requestTransient()
        speaker.say(Phrase.SongChoice, candidates[0].spoken, candidates[1].spoken)
        return PlayResult.Asked
    }

    /** Acts on the rider's answer to the question. */
    suspend fun handle(transcript: String) {
        val chosen = when (parser.parse(transcript)) {
            SongChoiceAnswer.First -> options.getOrNull(0)
            SongChoiceAnswer.Second -> options.getOrNull(1)
            SongChoiceAnswer.No -> {
                discard()
                speaker.say(Phrase.Cancelled)
                return
            }

            SongChoiceAnswer.Unknown -> {
                speaker.say(Phrase.SongChoiceHelp)
                return
            }
        } ?: return
        discard()
        focus.abandon()
        delay(focusSettleMs)
        Logger.i("Chosen: ${chosen.spoken}", tag = "BikeMode")
        when (music.play(chosen)) {
            PlayResult.Playing, PlayResult.Asked -> Unit
            PlayResult.NotConnected -> {
                focus.requestTransient()
                speaker.say(Phrase.SpotifyNotConnected)
            }

            is PlayResult.Failed -> {
                focus.requestTransient()
                speaker.say(Phrase.PlayFailed)
            }
        }
    }

    /** Drops the question, if there is one. */
    fun discard() {
        options = emptyList()
    }

    private companion object {
        const val focusSettleMs = 300L
    }
}
