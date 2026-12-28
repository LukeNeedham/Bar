package com.lukeneedham.bar.apps

import androidx.compose.foundation.background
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.nicknames_delete
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** One nickname, with a button to delete it. */
@Composable
internal fun NicknameRow(nickname: String, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Row(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(theme.colors.card.background).padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = nickname,
            modifier = Modifier.weight(1f),
            style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp),
        )
        IconButtonDelete(description = stringResource(Res.string.nicknames_delete, nickname), onClick = onDelete)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { NicknameRow(nickname = "directions", onDelete = {}) }
}

@Preview
@Composable
private fun PreviewLong() {
    AppTheme { NicknameRow(nickname = "a very long nickname that does not fit on one line of the screen at all", onDelete = {}) }
}
