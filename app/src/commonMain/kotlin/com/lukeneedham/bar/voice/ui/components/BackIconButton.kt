package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_back
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The arrow that goes back: an icon button of 48 dp. */
@Composable
internal fun BackIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = AppTheme.current.colors.text
    val description = stringResource(Res.string.models_back)
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val stroke = 2.dp.toPx()
            val tip = Offset(size.width * 0.18f, size.height * 0.5f)
            drawLine(color, Offset(size.width * 0.86f, size.height * 0.5f), tip, stroke, StrokeCap.Round)
            drawLine(color, tip, Offset(size.width * 0.48f, size.height * 0.2f), stroke, StrokeCap.Round)
            drawLine(color, tip, Offset(size.width * 0.48f, size.height * 0.8f), stroke, StrokeCap.Round)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { BackIconButton(onClick = {}) }
}
