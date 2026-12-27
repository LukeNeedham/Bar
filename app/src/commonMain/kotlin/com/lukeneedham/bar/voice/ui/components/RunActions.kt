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
import com.lukeneedham.bar.generated.resources.voice_test_stage_answer
import com.lukeneedham.bar.generated.resources.voice_test_stage_item
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.CommandStage
import org.jetbrains.compose.resources.stringResource

/**
 * Carries the command of the result out, on demand: for real, without a sound. While it runs or listens ([isBusy]) the button only stops it. When the
 * command has a part that waits for a listening of its own ([nextStage]), the button is for that part: it says what it listens for.
 */
@Composable
internal fun RunActions(
    isBusy: Boolean,
    nextStage: CommandStage?,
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
            val label = when (nextStage) {
                CommandStage.WishlistItem -> Res.string.voice_test_stage_item
                CommandStage.WishlistAnswer -> Res.string.voice_test_stage_answer
                null -> Res.string.voice_test_carry_out
            }
            AppButton(text = stringResource(label), onClick = onCarryOut)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        RunActions(isBusy = false, nextStage = null, onCarryOut = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewBusy() {
    AppTheme {
        RunActions(isBusy = true, nextStage = null, onCarryOut = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewWishlistItem() {
    AppTheme {
        RunActions(isBusy = false, nextStage = CommandStage.WishlistItem, onCarryOut = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewWishlistAnswer() {
    AppTheme {
        RunActions(isBusy = false, nextStage = CommandStage.WishlistAnswer, onCarryOut = {}, onStop = {}, modifier = Modifier.padding(16.dp))
    }
}
