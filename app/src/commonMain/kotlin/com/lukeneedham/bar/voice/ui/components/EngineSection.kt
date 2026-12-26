package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_engine_cloud
import com.lukeneedham.bar.generated.resources.voice_test_engine_device
import com.lukeneedham.bar.generated.resources.voice_test_engine_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import org.jetbrains.compose.resources.stringResource

/** The engine that the next listening uses: the choices, and which model the chosen one sends ([model] null: the on-device recognizer). */
@Composable
internal fun EngineSection(
    choices: List<SpeechChoice>,
    choice: SpeechChoice,
    model: String?,
    onChoose: (SpeechChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        BasicText(
            text = stringResource(Res.string.voice_test_engine_title),
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        )
        SpeechChoiceSelector(choices = choices, selected = choice, onSelect = onChoose)
        HintText(
            if (model != null) {
                stringResource(Res.string.voice_test_engine_cloud, model)
            } else {
                stringResource(Res.string.voice_test_engine_device)
            },
        )
    }
}

@Preview
@Composable
private fun Preview() {
    val device = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    AppTheme { EngineSection(choices = listOf(device), choice = device, model = null, onChoose = {}) }
}

@Preview
@Composable
private fun PreviewCloud() {
    val device = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    val groq = SpeechChoice("groq", "Groq speech", isOnDevice = false)
    AppTheme { EngineSection(choices = listOf(device, groq), choice = groq, model = "whisper-large-v3-turbo", onChoose = {}) }
}

@Preview
@Composable
private fun PreviewLongNames() {
    val device = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    val custom = SpeechChoice("custom", "My own speech server at home with a long name", isOnDevice = false)
    AppTheme { EngineSection(choices = listOf(device, custom), choice = custom, model = "a-very-long-model-name-v3", onChoose = {}) }
}
