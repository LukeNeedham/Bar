package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_typed_hint
import com.lukeneedham.bar.generated.resources.voice_test_typed_label
import com.lukeneedham.bar.generated.resources.voice_test_typed_send
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Written input: a text box for the command and the button that sends it. */
@Composable
internal fun WrittenInputSection(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HintText(stringResource(Res.string.voice_test_typed_hint))
        AppTextField(label = stringResource(Res.string.voice_test_typed_label), value = text, onValueChange = onTextChange)
        AppButton(text = stringResource(Res.string.voice_test_typed_send), onClick = onSend)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { WrittenInputSection(text = "", onTextChange = {}, onSend = {}) }
}

@Preview
@Composable
private fun PreviewFilled() {
    AppTheme { WrittenInputSection(text = "play Dog Days Are Over by Florence and the Machine", onTextChange = {}, onSend = {}) }
}

@Preview
@Composable
private fun PreviewLong() {
    AppTheme {
        WrittenInputSection(
            text = "please set a timer for ten minutes and then play something by Florence and the Machine, and tell me the time as well",
            onTextChange = {},
            onSend = {},
        )
    }
}
