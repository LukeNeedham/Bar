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
import com.lukeneedham.bar.generated.resources.voice_test_input_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.BuilderStep
import com.lukeneedham.bar.voice.bike.BuilderToken
import com.lukeneedham.bar.voice.ui.CommandBuilderActions
import com.lukeneedham.bar.voice.ui.CommandBuilderUiState
import com.lukeneedham.bar.voice.ui.VoiceTestInput
import com.lukeneedham.bar.voice.ui.VoiceTestPhase
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import org.jetbrains.compose.resources.stringResource

/** How the command is given: the choice between voice and written input, and the one that is chosen. What happens to the text afterwards is the same for both. */
@Composable
internal fun CommandInputSection(
    input: VoiceTestInput,
    typedText: String,
    choices: List<SpeechChoice>,
    choice: SpeechChoice,
    model: String?,
    useHints: Boolean,
    phase: VoiceTestPhase,
    onInputChange: (VoiceTestInput) -> Unit,
    onTypedTextChange: (String) -> Unit,
    onSendTyped: () -> Unit,
    onChoose: (SpeechChoice) -> Unit,
    onUseHints: (Boolean) -> Unit,
    onMicTap: () -> Unit,
    modifier: Modifier = Modifier,
    builder: CommandBuilderUiState = CommandBuilderUiState(),
    builderActions: CommandBuilderActions = CommandBuilderActions(),
) {
    val theme = AppTheme.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        BasicText(
            text = stringResource(Res.string.voice_test_input_title),
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
        )
        InputModeSelector(selected = input, onSelect = onInputChange)
        when (input) {
            VoiceTestInput.Voice -> VoiceInputSection(
                choices = choices,
                choice = choice,
                model = model,
                useHints = useHints,
                phase = phase,
                onChoose = onChoose,
                onUseHints = onUseHints,
                onMicTap = onMicTap,
            )

            VoiceTestInput.Written -> WrittenInputSection(text = typedText, onTextChange = onTypedTextChange, onSend = onSendTyped)

            VoiceTestInput.Constructed -> CommandBuilderSection(state = builder, actions = builderActions, onSend = onSendTyped)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    val device = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    AppTheme {
        CommandInputSection(
            input = VoiceTestInput.Voice, typedText = "", choices = listOf(device), choice = device, model = null, useHints = true, phase = VoiceTestPhase.Idle,
            onInputChange = {}, onTypedTextChange = {}, onSendTyped = {}, onChoose = {}, onUseHints = {}, onMicTap = {},
        )
    }
}

@Preview
@Composable
private fun PreviewConstructed() {
    val device = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    AppTheme {
        CommandInputSection(
            input = VoiceTestInput.Constructed, typedText = "play artist", choices = listOf(device), choice = device, model = null, useHints = true, phase = VoiceTestPhase.Idle,
            onInputChange = {}, onTypedTextChange = {}, onSendTyped = {}, onChoose = {}, onUseHints = {}, onMicTap = {},
            builder = CommandBuilderUiState(
                tokens = listOf(BuilderToken.Word("play"), BuilderToken.Word("artist")),
                step = BuilderStep(slots = listOf("query")),
            ),
        )
    }
}

@Preview
@Composable
private fun PreviewWritten() {
    val device = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    AppTheme {
        CommandInputSection(
            input = VoiceTestInput.Written, typedText = "what time is it", choices = listOf(device), choice = device, model = null, useHints = true, phase = VoiceTestPhase.Idle,
            onInputChange = {}, onTypedTextChange = {}, onSendTyped = {}, onChoose = {}, onUseHints = {}, onMicTap = {},
        )
    }
}
