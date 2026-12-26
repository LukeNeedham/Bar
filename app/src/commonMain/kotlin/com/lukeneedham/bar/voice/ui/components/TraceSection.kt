package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import com.lukeneedham.bar.voice.whisper.SpeechChoice

/** The steps: what was heard, what was cleaned off it, the phrases that fitted, what came out and, for a song, how Spotify's results were ranked. */
@Composable
internal fun TraceSection(
    choice: SpeechChoice?,
    model: String?,
    trace: IntentTrace,
    parameters: List<Pair<String, String>>,
    ranking: SongRankingReport?,
    isRetryingRanking: Boolean,
    onRetryRanking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HeardCard(choice = choice, model = model, transcript = trace.transcript)
        CleanedCard(normalized = trace.normalized, politeRemoved = trace.politeRemoved, text = trace.text)
        AttemptsCard(attempts = trace.attempts)
        ResultCard(trace = trace, parameters = parameters)
        if (ranking != null) {
            RankingCard(ranking = ranking, isRetrying = isRetryingRanking, onRetry = onRetryRanking)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    val query = "dog days are over by florence and the machine"
    val command = VoiceCommand.PlaySong(query)
    val dogDays = SongCandidate("spotify:track:1", "Dog Days Are Over", "Florence + The Machine")
    AppTheme {
        TraceSection(
            choice = SpeechChoice("groq", "Groq speech", isOnDevice = false),
            model = "whisper-large-v3-turbo",
            trace = IntentTrace(
                transcript = "Please play $query",
                normalized = "please play $query",
                politeRemoved = listOf("please"),
                text = "play $query",
                attempts = listOf(IntentAttempt(CommandAction.playSong, "play {query}", query, query, command)),
                result = IntentResult.Matched(command),
            ),
            parameters = listOf("query" to query),
            ranking = SongRankingReport.Found(listOf(SongRanker.Scored(dogDays, 1.0)), SongMatch.Confident(dogDays)),
            isRetryingRanking = false,
            onRetryRanking = {},
        )
    }
}

@Preview
@Composable
private fun PreviewNoMatch() {
    AppTheme {
        TraceSection(
            choice = SpeechChoice("device", "On-device recognizer", isOnDevice = true),
            model = null,
            trace = IntentTrace(
                transcript = "What is the capital of France?",
                normalized = "what is the capital of france",
                politeRemoved = emptyList(),
                text = "what is the capital of france",
                attempts = emptyList(),
                result = IntentResult.NoMatch("What is the capital of France?"),
            ),
            parameters = emptyList(),
            ranking = null,
            isRetryingRanking = false,
            onRetryRanking = {},
        )
    }
}

@Preview
@Composable
private fun PreviewTyped() {
    AppTheme {
        TraceSection(
            choice = null,
            model = null,
            trace = IntentTrace(
                transcript = "what time is it",
                normalized = "what time is it",
                politeRemoved = emptyList(),
                text = "what time is it",
                attempts = emptyList(),
                result = IntentResult.NoMatch("what time is it"),
            ),
            parameters = emptyList(),
            ranking = null,
            isRetryingRanking = false,
            onRetryRanking = {},
        )
    }
}

@Preview
@Composable
private fun PreviewRankingFailed() {
    val query = "dog days are over"
    val command = VoiceCommand.PlaySong(query)
    AppTheme {
        TraceSection(
            choice = SpeechChoice("groq", "Groq speech", isOnDevice = false),
            model = "whisper-large-v3-turbo",
            trace = IntentTrace(
                transcript = "play $query",
                normalized = "play $query",
                politeRemoved = emptyList(),
                text = "play $query",
                attempts = listOf(IntentAttempt(CommandAction.playSong, "play {query}", query, query, command)),
                result = IntentResult.Matched(command),
            ),
            parameters = listOf("query" to query),
            ranking = SongRankingReport.Failed("Timed out after 10 s while getting the access token"),
            isRetryingRanking = false,
            onRetryRanking = {},
        )
    }
}
