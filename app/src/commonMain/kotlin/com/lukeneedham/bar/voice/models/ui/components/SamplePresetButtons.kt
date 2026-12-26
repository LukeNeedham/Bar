package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.model_sample_presets
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ui.SamplePreset
import com.lukeneedham.bar.voice.ui.components.AppButton
import org.jetbrains.compose.resources.stringResource

/** A button for each text to try a voice on; a tap sends the text of the preset to [onPick]. */
@Composable
internal fun SamplePresetButtons(onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        BasicText(
            text = stringResource(Res.string.model_sample_presets),
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 14.sp, lineHeight = 20.sp),
        )
        SamplePreset.entries.forEach { preset ->
            val text = stringResource(preset.text)
            AppButton(text = stringResource(preset.label), onClick = { onPick(text) })
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SamplePresetButtons(onPick = {}) }
}
