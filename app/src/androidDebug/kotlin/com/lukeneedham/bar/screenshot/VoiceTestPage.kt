package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.IntentAttempt
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.IntentTrace
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongMatch
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongRankingReport
import com.lukeneedham.bar.voice.ui.VoiceTestOutcome
import com.lukeneedham.bar.voice.ui.VoiceTestPageContent
import com.lukeneedham.bar.voice.ui.VoiceTestUiState
import com.lukeneedham.bar.voice.whisper.SpeechChoice

/** Rendered by CI to docs/screenshots/<position in order.txt>-VoiceTestPage.png. */
@Preview
@Composable
private fun VoiceTestPageScreenshot() {
    val query = "dog days are over by florence and the machine"
    val command = VoiceCommand.PlaySong(query)
    val groq = SpeechChoice("groq", "Groq speech", isOnDevice = false)
    val device = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    val state = VoiceTestUiState(
        choice = groq,
        choices = listOf(groq, SpeechChoice("openai", "OpenAI speech", isOnDevice = false), device),
        model = "whisper-large-v3-turbo",
        sentHints = listOf("Genie", "judith", "Hey", "Hi", "timer", "alarm", "navigate", "Spotify"),
        outcome = VoiceTestOutcome.Heard(
            choice = groq,
            model = "whisper-large-v3-turbo",
            trace = IntentTrace(
                transcript = "Please play Dog Days Are Over by Florence and the Machine",
                normalized = "please play $query",
                politeRemoved = listOf("please"),
                text = "play $query",
                attempts = listOf(IntentAttempt(CommandAction.playSong, "play {query}", query, query, command)),
                result = IntentResult.Matched(command),
            ),
            parameters = listOf("query" to query),
            ranking = SongRankingReport.Found(
                ranked = listOf(
                    SongRanker.Scored(SongCandidate("spotify:track:1", "Dog Days Are Over", "Florence + The Machine"), 1.0),
                    SongRanker.Scored(SongCandidate("spotify:track:2", "Dog Days Are Over - Live", "Florence + The Machine"), 0.95),
                    SongRanker.Scored(SongCandidate("spotify:artist:3", "Florence + The Machine", "", isArtist = true), 0.62),
                ),
                match = SongMatch.Confident(SongCandidate("spotify:track:1", "Dog Days Are Over", "Florence + The Machine")),
            ),
        ),
    )
    AppTheme {
        VoiceTestPageContent(state = state, onInputChange = {}, onTypedTextChange = {}, onSendTyped = {}, onChoose = {}, onUseHints = {}, onCarryOut = {}, onNarrate = {}, onMicTap = {}, onRetryRanking = {}, onProbePlayNow = {}, onProbePlayLater = {}, onBack = {})
    }
}
