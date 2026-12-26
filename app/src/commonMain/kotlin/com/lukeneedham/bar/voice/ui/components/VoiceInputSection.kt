package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.VoiceTestPhase
import com.lukeneedham.bar.voice.whisper.SpeechChoice

/** Voice input: the speech engine to listen with, the hints switch and the button that listens. */
@Composable
internal fun VoiceInputSection(
    choices: List<SpeechChoice>,
    choice: SpeechChoice,
    model: String?,
    useHints: Boolean,
    phase: VoiceTestPhase,
    onChoose: (SpeechChoice) -> Unit,
    onUseHints: (Boolean) -> Unit,
    onMicTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        EngineSection(choices = choices, choice = choice, model = model, onChoose = onChoose)
        UseHintsSection(useHints = useHints, onUseHints = onUseHints)
        MicButton(phase = phase, onClick = onMicTap)
    }
}

@Preview
@Composable
private fun Preview() {
    val device = SpeechChoice("device", "On-device recognizer", isOnDevice = true)
    AppTheme {
        VoiceInputSection(
            choices = listOf(device), choice = device, model = null, useHints = true, phase = VoiceTestPhase.Idle,
            onChoose = {}, onUseHints = {}, onMicTap = {},
        )
    }
}

@Preview
@Composable
private fun PreviewListening() {
    val groq = SpeechChoice("groq", "Groq speech", isOnDevice = false)
    AppTheme {
        VoiceInputSection(
            choices = listOf(groq), choice = groq, model = "whisper-large-v3-turbo", useHints = false, phase = VoiceTestPhase.Listening,
            onChoose = {}, onUseHints = {}, onMicTap = {},
        )
    }
}
