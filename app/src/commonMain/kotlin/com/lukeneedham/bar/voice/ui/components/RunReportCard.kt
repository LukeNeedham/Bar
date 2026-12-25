package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_run_command
import com.lukeneedham.bar.generated.resources.voice_test_run_failed
import com.lukeneedham.bar.generated.resources.voice_test_run_not_run
import com.lukeneedham.bar.generated.resources.voice_test_run_ran
import com.lukeneedham.bar.generated.resources.voice_test_run_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.RunReport
import org.jetbrains.compose.resources.stringResource

/** What came of carrying out the command: the command it came to (the language model's tool call too) with its parameters, or why it was not. */
@Composable
internal fun RunReportCard(report: RunReport, modifier: Modifier = Modifier) {
    val rows = when (report) {
        is RunReport.Ran -> listOf(TestRow(stringResource(Res.string.voice_test_run_command), report.commandName)) +
            report.parameters.map { (name, value) -> TestRow(label = name, value = value) } +
            TestRow(label = null, value = stringResource(Res.string.voice_test_run_ran))
        is RunReport.NotRun -> listOf(
            TestRow(stringResource(Res.string.voice_test_run_command), report.commandName),
            TestRow(label = null, value = stringResource(Res.string.voice_test_run_not_run)),
        )
        is RunReport.Failed -> listOf(TestRow(stringResource(Res.string.voice_test_run_failed), report.reason))
    }
    TestSectionCard(title = stringResource(Res.string.voice_test_run_title), rows = rows, modifier = modifier)
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            RunReportCard(RunReport.Ran("SetTimer", listOf("seconds" to "600")))
        }
    }
}

@Preview
@Composable
private fun PreviewAnswer() {
    AppTheme {
        RunReportCard(RunReport.Ran("Speak", listOf("text" to "The moon is about 384,000 kilometres away.")), modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewNotRun() {
    AppTheme {
        RunReportCard(RunReport.NotRun("SendSignalVoice"), modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme {
        RunReportCard(RunReport.Failed("IllegalStateException: no clock app"), modifier = Modifier.padding(16.dp))
    }
}
