package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_carry_out
import com.lukeneedham.bar.generated.resources.voice_test_run_explain
import com.lukeneedham.bar.generated.resources.voice_test_run_stop
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** Carries the command of the result out, on demand: for real, without a sound. While it runs ([isBusy]) the button only stops it. */
@Composable
internal fun RunActions(
    isBusy: Boolean,
    onCarryOut: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicText(
            text = stringResource(Res.string.voice_test_run_explain),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        if (isBusy) {
            AppButton(text = stringResource(Res.string.voice_test_run_stop), onClick = onStop)
        } else {
            AppButton(text = stringResource(Res.string.voice_test_carry_out), onClick = onCarryOut)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        RunActions(isBusy = false, onCarryOut = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewBusy() {
    AppTheme {
        RunActions(isBusy = true, onCarryOut = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}
