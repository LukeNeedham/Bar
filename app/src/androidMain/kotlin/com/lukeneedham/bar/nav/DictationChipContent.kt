package com.lukeneedham.bar.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The chip above the keyboard while dictating: how long the recording is and how loud the voice is with a button to drop it, then
 * the start of what was typed with Undo, or what went wrong. Stateless: [state] in, [callbacks] out.
 */
@Composable
fun DictationChipContent(state: DictationChipState, callbacks: DictationChipCallbacks, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(AppTheme.current.navBar)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (state) {
            is DictationChipState.Listening -> {
                ChipText(elapsedText(state.elapsedMs), AppTheme.current.navBarListening)
                LevelMeter(state.level, Modifier.padding(horizontal = 12.dp))
                ChipIconButton(R.drawable.ic_nav_close, stringResource(R.string.dictation_close), callbacks.onClose)
            }

            DictationChipState.Working -> ChipText(stringResource(R.string.dictation_working))
            is DictationChipState.Inserted -> {
                ChipText(state.preview, modifier = Modifier.widthIn(max = 220.dp))
                if (state.canUndo) ChipAction(stringResource(R.string.dictation_undo), callbacks.onUndo)
            }

            DictationChipState.Copied -> ChipText(stringResource(R.string.dictation_copied))
            DictationChipState.NotHeard -> {
                ChipText(stringResource(R.string.dictation_not_heard))
                ChipAction(stringResource(R.string.dictation_try_again), callbacks.onTryAgain)
            }
        }
    }
}

@Composable
private fun ChipText(text: String, color: Color = AppTheme.current.onNavBar, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(color = color, fontSize = 16.sp, lineHeight = 20.sp, fontFamily = AppTheme.current.fontFamily),
        modifier = modifier,
    )
}

@Composable
private fun ChipAction(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(start = 8.dp)
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        ChipText(text, AppTheme.current.navBarCall)
    }
}

@Composable
private fun ChipIconButton(icon: Int, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(icon),
            description,
            colorFilter = ColorFilter.tint(AppTheme.current.onNavBar),
            modifier = Modifier.size(24.dp),
        )
    }
}

/** A bar that fills with the loudness of the voice. */
@Composable
private fun LevelMeter(level: Float, modifier: Modifier = Modifier) {
    Box(modifier = modifier.width(80.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(AppTheme.current.outline)) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width((80 * level.coerceIn(0f, 1f)).dp)
                .background(AppTheme.current.navBarListening),
        )
    }
}

/** The length of a recording as minutes and seconds: 7000 is "0:07". */
private fun elapsedText(elapsedMs: Long): String {
    val seconds = elapsedMs / 1000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}

@Preview
@Composable
private fun Preview() {
    AppTheme { DictationChipContent(DictationChipState.Listening(elapsedMs = 7_000, level = 0.6f), DictationChipCallbacks()) }
}

@Preview
@Composable
private fun PreviewWorking() {
    AppTheme { DictationChipContent(DictationChipState.Working, DictationChipCallbacks()) }
}

@Preview
@Composable
private fun PreviewInserted() {
    AppTheme { DictationChipContent(DictationChipState.Inserted("See you at the station at five", canUndo = true), DictationChipCallbacks()) }
}

@Preview
@Composable
private fun PreviewCopied() {
    AppTheme { DictationChipContent(DictationChipState.Copied, DictationChipCallbacks()) }
}

@Preview
@Composable
private fun PreviewNotHeard() {
    AppTheme { DictationChipContent(DictationChipState.NotHeard, DictationChipCallbacks()) }
}
