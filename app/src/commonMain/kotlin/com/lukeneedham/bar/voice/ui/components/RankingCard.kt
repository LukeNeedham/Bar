package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_ranking_artist
import com.lukeneedham.bar.generated.resources.voice_test_ranking_asks
import com.lukeneedham.bar.generated.resources.voice_test_ranking_failed
import com.lukeneedham.bar.generated.resources.voice_test_ranking_none
import com.lukeneedham.bar.generated.resources.voice_test_ranking_not_connected
import com.lukeneedham.bar.generated.resources.voice_test_ranking_plays
import com.lukeneedham.bar.generated.resources.voice_test_ranking_reason
import com.lukeneedham.bar.generated.resources.voice_test_ranking_retrying
import com.lukeneedham.bar.generated.resources.voice_test_ranking_score
import com.lukeneedham.bar.generated.resources.voice_test_ranking_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongMatch
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongRankingReport
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

/** How the results of Spotify's search were ranked, and what Bar would do with them. A failed request, or Spotify not connected yet, can be sent again. */
@Composable
internal fun RankingCard(ranking: SongRankingReport, isRetrying: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val canRetry = ranking is SongRankingReport.Failed || ranking is SongRankingReport.NotConnected
    TestSectionCard(
        title = stringResource(Res.string.voice_test_ranking_title),
        rows = if (isRetrying) {
            listOf(TestRow(label = null, value = stringResource(Res.string.voice_test_ranking_retrying)))
        } else {
            rankingRows(ranking)
        },
        modifier = modifier,
        action = if (canRetry && !isRetrying) {
            { RetryIconButton(onClick = onRetry) }
        } else {
            null
        },
    )
}

/** The best results of the search with their scores, and what Bar would do with them. */
@Composable
private fun rankingRows(ranking: SongRankingReport): List<TestRow> = when (ranking) {
    SongRankingReport.NotConnected -> listOf(TestRow(null, stringResource(Res.string.voice_test_ranking_not_connected)))
    is SongRankingReport.Failed -> listOf(
        TestRow(null, stringResource(Res.string.voice_test_ranking_failed)),
        TestRow(stringResource(Res.string.voice_test_ranking_reason), ranking.reason),
    )
    is SongRankingReport.Found -> {
        val rows = ranking.ranked.take(5).map { scored ->
            val name = if (scored.candidate.isArtist) {
                stringResource(Res.string.voice_test_ranking_artist, scored.candidate.title)
            } else {
                scored.candidate.spoken
            }
            TestRow(stringResource(Res.string.voice_test_ranking_score, (scored.score * 100).roundToInt()), name)
        }
        val decision = when (val match = ranking.match) {
            is SongMatch.Confident -> stringResource(Res.string.voice_test_ranking_plays, match.candidate.spoken)
            is SongMatch.Unsure -> stringResource(
                Res.string.voice_test_ranking_asks,
                match.options.getOrNull(0)?.spoken.orEmpty(),
                match.options.getOrNull(1)?.spoken.orEmpty(),
            )
            SongMatch.None -> stringResource(Res.string.voice_test_ranking_none)
        }
        rows + TestRow(null, decision)
    }
}

@Preview
@Composable
private fun Preview() {
    val dogDays = SongCandidate("spotify:track:1", "Dog Days Are Over", "Florence + The Machine")
    AppTheme {
        RankingCard(
            ranking = SongRankingReport.Found(
                ranked = listOf(
                    SongRanker.Scored(dogDays, 1.0),
                    SongRanker.Scored(SongCandidate("spotify:artist:2", "Florence + The Machine", "", isArtist = true), 0.62),
                ),
                match = SongMatch.Confident(dogDays),
            ),
            isRetrying = false,
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme { RankingCard(ranking = SongRankingReport.Failed("Timed out after 10 s while getting the access token"), isRetrying = false, onRetry = {}) }
}

@Preview
@Composable
private fun PreviewNotConnected() {
    AppTheme { RankingCard(ranking = SongRankingReport.NotConnected, isRetrying = false, onRetry = {}) }
}

@Preview
@Composable
private fun PreviewRetrying() {
    AppTheme { RankingCard(ranking = SongRankingReport.Failed("Timed out"), isRetrying = true, onRetry = {}) }
}

@Preview
@Composable
private fun PreviewNone() {
    AppTheme { RankingCard(ranking = SongRankingReport.Found(ranked = emptyList(), match = SongMatch.None), isRetrying = false, onRetry = {}) }
}
