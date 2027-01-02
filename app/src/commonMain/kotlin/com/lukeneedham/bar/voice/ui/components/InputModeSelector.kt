package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_input_constructed
import com.lukeneedham.bar.generated.resources.voice_test_input_voice
import com.lukeneedham.bar.generated.resources.voice_test_input_written
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.VoiceTestInput
import org.jetbrains.compose.resources.stringResource

/** One chip for each way to give the command (voice, written or constructed), the [selected] one filled. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InputModeSelector(selected: VoiceTestInput, onSelect: (VoiceTestInput) -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    FlowRow(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        VoiceTestInput.entries.forEach { input ->
            val isSelected = input == selected
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) theme.colors.accent.background else theme.colors.card.background)
                    .clickable(role = Role.RadioButton) { onSelect(input) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = stringResource(
                        when (input) {
                            VoiceTestInput.Voice -> Res.string.voice_test_input_voice
                            VoiceTestInput.Written -> Res.string.voice_test_input_written
                            VoiceTestInput.Constructed -> Res.string.voice_test_input_constructed
                        },
                    ),
                    style = TextStyle(
                        color = if (isSelected) theme.colors.accent.text else theme.colors.card.text,
                        fontFamily = theme.typefaces.body,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { InputModeSelector(selected = VoiceTestInput.Voice, onSelect = {}) }
}

@Preview
@Composable
private fun PreviewConstructed() {
    AppTheme { InputModeSelector(selected = VoiceTestInput.Constructed, onSelect = {}) }
}

@Preview
@Composable
private fun PreviewWritten() {
    AppTheme { InputModeSelector(selected = VoiceTestInput.Written, onSelect = {}) }
}
