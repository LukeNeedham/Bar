package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_stage_heard
import com.lukeneedham.bar.generated.resources.voice_test_stage_nothing_heard
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.CommandStage
import com.lukeneedham.bar.voice.bike.ExecutionOutcome
import com.lukeneedham.bar.voice.bike.RunReport
import com.lukeneedham.bar.voice.ui.StageRun
import org.jetbrains.compose.resources.stringResource

/** What one later stage of a command came to: the words that were heard for it, what came of it and what it says (with the Narrate buttons). */
@Composable
internal fun StageRunSection(
    stage: StageRun,
    isNarrating: Boolean,
    onNarrate: (String) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TestSectionCard(
            title = stringResource(Res.string.voice_test_stage_heard),
            rows = listOf(TestRow(label = null, value = stage.heard ?: stringResource(Res.string.voice_test_stage_nothing_heard))),
        )
        RunReportCard(stage.report)
        val report = stage.report
        if (report is RunReport.Ran) {
            NarrationCard(lines = report.said, isNarrating = isNarrating, onNarrate = onNarrate, onStop = onStop)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        StageRunSection(
            stage = StageRun(
                heard = "I want it to show the back button in pink",
                report = RunReport.Ran(
                    "WishlistItem",
                    listOf("heard" to "I want it to show the back button in pink"),
                    listOf("Added to the PoetryBook wishlist, it is on the repo. Start work on it now?"),
                    ExecutionOutcome.Done,
                    CommandStage.WishlistAnswer,
                ),
            ),
            isNarrating = false,
            onNarrate = {},
            onStop = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewNothingHeard() {
    AppTheme {
        StageRunSection(
            stage = StageRun(heard = null, report = RunReport.Ran("WishlistItem", emptyList(), listOf("I did not catch that."), ExecutionOutcome.Done)),
            isNarrating = false,
            onNarrate = {},
            onStop = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme {
        StageRunSection(
            stage = StageRun(heard = null, report = RunReport.Failed("UnknownHostException: Unable to resolve host \"api.groq.com\"")),
            isNarrating = false,
            onNarrate = {},
            onStop = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
