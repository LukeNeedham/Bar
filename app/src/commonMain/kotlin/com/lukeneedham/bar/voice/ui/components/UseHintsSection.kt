package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_hints_explain
import com.lukeneedham.bar.generated.resources.voice_test_hints_off
import com.lukeneedham.bar.generated.resources.voice_test_hints_on
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** The switch that sends the hints to the engine or not, with its explanation. */
@Composable
internal fun UseHintsSection(useHints: Boolean, onUseHints: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HintText(stringResource(Res.string.voice_test_hints_explain))
        AppButton(
            text = stringResource(if (useHints) Res.string.voice_test_hints_on else Res.string.voice_test_hints_off),
            onClick = { onUseHints(!useHints) },
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { UseHintsSection(useHints = true, onUseHints = {}) }
}

@Preview
@Composable
private fun PreviewOff() {
    AppTheme { UseHintsSection(useHints = false, onUseHints = {}) }
}
