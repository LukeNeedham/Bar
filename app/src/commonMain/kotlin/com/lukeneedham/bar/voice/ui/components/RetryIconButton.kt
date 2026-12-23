package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.ic_retry
import com.lukeneedham.bar.generated.resources.voice_test_retry
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** An icon button that sends the same request again. */
@Composable
internal fun RetryIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_retry),
            contentDescription = stringResource(Res.string.voice_test_retry),
            modifier = Modifier.size(24.dp),
            colorFilter = ColorFilter.tint(theme.colors.card.text),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        RetryIconButton(onClick = {})
    }
}
