package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_choice_groq
import com.lukeneedham.bar.generated.resources.voice_test_choice_on_device
import com.lukeneedham.bar.generated.resources.voice_test_choice_open_ai
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One chip per speech engine, the [selected] one filled: exactly one engine is used, never a fallback. */
@Composable
internal fun SpeechChoiceSelector(selected: SpeechChoice, onSelect: (SpeechChoice) -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SpeechChoice.entries.forEach { choice ->
            val isSelected = choice == selected
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) theme.colors.accent.background else theme.colors.card.background)
                    .clickable(role = Role.RadioButton) { onSelect(choice) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = stringResource(
                        when (choice) {
                            SpeechChoice.OpenAi -> Res.string.voice_test_choice_open_ai
                            SpeechChoice.Groq -> Res.string.voice_test_choice_groq
                            SpeechChoice.OnDevice -> Res.string.voice_test_choice_on_device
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
    AppTheme {
        SpeechChoiceSelector(selected = SpeechChoice.Groq, onSelect = {})
    }
}
