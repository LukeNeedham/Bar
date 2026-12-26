package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.model_sample_failed
import com.lukeneedham.bar.generated.resources.model_sample_not_available
import com.lukeneedham.bar.generated.resources.model_sample_playing
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ui.SamplePhase
import org.jetbrains.compose.resources.stringResource

/** What the sample is doing, or why it failed; nothing while it is idle. A failure is in the failed colour. */
@Composable
internal fun SampleMessage(phase: SamplePhase, error: String, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    val message = when (phase) {
        SamplePhase.Idle -> null
        SamplePhase.Playing -> stringResource(Res.string.model_sample_playing)
        SamplePhase.Failed -> stringResource(Res.string.model_sample_failed, error)
        SamplePhase.NotAvailable -> stringResource(Res.string.model_sample_not_available)
    } ?: return
    BasicText(
        text = message,
        modifier = modifier,
        style = TextStyle(
            color = if (phase == SamplePhase.Failed || phase == SamplePhase.NotAvailable) theme.colors.status.failed else theme.colors.text,
            fontFamily = theme.typefaces.body,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SampleMessage(phase = SamplePhase.Playing, error = "") }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme { SampleMessage(phase = SamplePhase.Failed, error = "HTTP 401: the key was not accepted by the provider") }
}

@Preview
@Composable
private fun PreviewNotAvailable() {
    AppTheme { SampleMessage(phase = SamplePhase.NotAvailable, error = "") }
}

@Preview
@Composable
private fun PreviewIdle() {
    AppTheme { SampleMessage(phase = SamplePhase.Idle, error = "") }
}
