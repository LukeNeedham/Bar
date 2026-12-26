package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_narrate
import com.lukeneedham.bar.generated.resources.voice_test_run_says_nothing
import com.lukeneedham.bar.generated.resources.voice_test_run_stop
import com.lukeneedham.bar.generated.resources.voice_test_says_title
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/**
 * What the carried out command says, as text, each line with a button beside it that narrates it out loud with the voice of the app (the provider's,
 * when a cloud voice is in use). While one is narrated ([isNarrating]) the buttons stop it.
 */
@Composable
internal fun NarrationCard(
    lines: List<String>,
    isNarrating: Boolean,
    onNarrate: (String) -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.voice_test_says_title),
            style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        )
        if (lines.isEmpty()) {
            BasicText(
                text = stringResource(Res.string.voice_test_run_says_nothing),
                style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
            )
        }
        lines.forEach { line ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BasicText(
                    text = line,
                    modifier = Modifier.weight(1f),
                    style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
                )
                AppButton(
                    text = stringResource(if (isNarrating) Res.string.voice_test_run_stop else Res.string.voice_test_narrate),
                    onClick = if (isNarrating) onStop else ({ onNarrate(line) }),
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        NarrationCard(lines = listOf("Timer set for ten minutes."), isNarrating = false, onNarrate = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewSeveralLines() {
    AppTheme {
        NarrationCard(
            lines = listOf("The moon is about 384,000 kilometres away.", "Light takes just over a second to travel that far."),
            isNarrating = false,
            onNarrate = {},
            onStop = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewNarrating() {
    AppTheme {
        NarrationCard(lines = listOf("It is five o'clock."), isNarrating = true, onNarrate = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewNothing() {
    AppTheme {
        NarrationCard(lines = emptyList(), isNarrating = false, onNarrate = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}
