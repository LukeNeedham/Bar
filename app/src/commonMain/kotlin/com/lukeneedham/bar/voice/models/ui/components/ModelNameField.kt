package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.model_model_name
import com.lukeneedham.bar.generated.resources.model_model_name_default
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.components.AppTextField
import org.jetbrains.compose.resources.stringResource

/** The field of the model's name; [defaultModelName] is what an empty field means (empty when there is no default). */
@Composable
internal fun ModelNameField(defaultModelName: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    AppTextField(
        label = if (defaultModelName.isEmpty()) {
            stringResource(Res.string.model_model_name)
        } else {
            stringResource(Res.string.model_model_name_default, defaultModelName)
        },
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { ModelNameField(defaultModelName = "gpt-4o-transcribe", value = "", onValueChange = {}) }
}

@Preview
@Composable
private fun PreviewNoDefault() {
    AppTheme { ModelNameField(defaultModelName = "", value = "", onValueChange = {}) }
}

@Preview
@Composable
private fun PreviewFilled() {
    AppTheme { ModelNameField(defaultModelName = "gpt-4o-transcribe", value = "whisper-1", onValueChange = {}) }
}
