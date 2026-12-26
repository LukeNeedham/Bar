package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_engine_label
import com.lukeneedham.bar.generated.resources.voice_test_heard_title
import com.lukeneedham.bar.generated.resources.voice_test_typed_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.EngineName
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import org.jetbrains.compose.resources.stringResource

/** What the engine heard, word for word, and which engine it was; for a typed command ([choice] null) what was typed. */
@Composable
internal fun HeardCard(choice: SpeechChoice?, model: String?, transcript: String, modifier: Modifier = Modifier) {
    val rows = mutableListOf(TestRow(label = null, value = transcript))
    if (choice != null) rows += TestRow(stringResource(Res.string.voice_test_engine_label), EngineName.of(choice, model))
    TestSectionCard(
        title = stringResource(if (choice != null) Res.string.voice_test_heard_title else Res.string.voice_test_typed_title),
        rows = rows,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        HeardCard(SpeechChoice("groq", "Groq speech", isOnDevice = false), "whisper-large-v3-turbo", "Please play Dog Days Are Over by Florence and the Machine")
    }
}

@Preview
@Composable
private fun PreviewTyped() {
    AppTheme { HeardCard(choice = null, model = null, transcript = "play Dog Days Are Over by Florence and the Machine") }
}

@Preview
@Composable
private fun PreviewDevice() {
    AppTheme { HeardCard(SpeechChoice("device", "On-device recognizer", isOnDevice = true), null, "next song") }
}
