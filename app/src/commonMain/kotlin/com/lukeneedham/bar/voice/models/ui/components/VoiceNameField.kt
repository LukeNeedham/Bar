package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.model_voice_name
import com.lukeneedham.bar.generated.resources.model_voice_name_default
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.components.AppTextField
import org.jetbrains.compose.resources.stringResource

/** The field of the voice's name; [defaultVoiceName] is what an empty field means (empty when there is no default). */
@Composable
internal fun VoiceNameField(defaultVoiceName: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    AppTextField(
        label = if (defaultVoiceName.isEmpty()) {
            stringResource(Res.string.model_voice_name)
        } else {
            stringResource(Res.string.model_voice_name_default, defaultVoiceName)
        },
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { VoiceNameField(defaultVoiceName = "coral", value = "", onValueChange = {}) }
}

@Preview
@Composable
private fun PreviewNoDefault() {
    AppTheme { VoiceNameField(defaultVoiceName = "", value = "", onValueChange = {}) }
}

@Preview
@Composable
private fun PreviewFilled() {
    AppTheme { VoiceNameField(defaultVoiceName = "coral", value = "alloy", onValueChange = {}) }
}
