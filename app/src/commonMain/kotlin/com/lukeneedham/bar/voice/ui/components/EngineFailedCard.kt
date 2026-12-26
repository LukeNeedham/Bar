package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_engine_label
import com.lukeneedham.bar.generated.resources.voice_test_failed_no_fallback
import com.lukeneedham.bar.generated.resources.voice_test_failed_reason
import com.lukeneedham.bar.generated.resources.voice_test_failed_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.EngineName
import com.lukeneedham.bar.voice.ui.VoiceTestOutcome
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import org.jetbrains.compose.resources.stringResource

/** The chosen engine could not do it: which engine, why, and that no other was tried. */
@Composable
internal fun EngineFailedCard(outcome: VoiceTestOutcome.Failed, modifier: Modifier = Modifier) {
    TestSectionCard(
        title = stringResource(Res.string.voice_test_failed_title),
        rows = listOf(
            TestRow(stringResource(Res.string.voice_test_engine_label), EngineName.of(outcome.choice, outcome.model)),
            TestRow(stringResource(Res.string.voice_test_failed_reason), outcome.reason),
            TestRow(label = null, value = stringResource(Res.string.voice_test_failed_no_fallback)),
        ),
        modifier = modifier,
    )
}

@Preview
@Composable
private fun Preview() {
    val choice = SpeechChoice("openai", "OpenAI speech", isOnDevice = false)
    AppTheme { EngineFailedCard(VoiceTestOutcome.Failed(choice, "gpt-4o-transcribe", "UnknownHostException: Unable to resolve host \"api.openai.com\"")) }
}

@Preview
@Composable
private fun PreviewDevice() {
    val choice = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    AppTheme { EngineFailedCard(VoiceTestOutcome.Failed(choice, null, "The recognizer is not available on this phone")) }
}

@Preview
@Composable
private fun PreviewLongReason() {
    val choice = SpeechChoice("groq", "Groq speech", isOnDevice = false)
    AppTheme { EngineFailedCard(VoiceTestOutcome.Failed(choice, "whisper-large-v3-turbo", "HTTP 429: rate limit reached for the model in the organization, try again in 20 seconds or ask for a higher limit")) }
}
