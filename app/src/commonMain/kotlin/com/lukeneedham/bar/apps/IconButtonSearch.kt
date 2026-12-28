package com.lukeneedham.bar.apps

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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme

/** A magnifying glass icon button of 48 dp, with the [description] a screen reader says. */
@Composable
internal fun IconButtonSearch(description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = AppTheme.current.colors.text
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val stroke = 2.dp.toPx()
            val radius = size.width * 0.28f
            val center = Offset(size.width * 0.42f, size.height * 0.42f)
            drawCircle(color, radius, center, style = Stroke(stroke))
            val edge = Offset(center.x + radius * 0.71f, center.y + radius * 0.71f)
            drawLine(color, edge, Offset(size.width * 0.88f, size.height * 0.88f), stroke, StrokeCap.Round)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { IconButtonSearch(description = "Search", onClick = {}) }
}
