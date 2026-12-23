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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One step of the voice test: a [title] and rows of a [TestRow.label] (grey, may be missing) over its value. */
@Composable
internal fun TestSectionCard(
    title: String,
    rows: List<TestRow>,
    modifier: Modifier = Modifier,
    /** An icon button at the end of the title line, such as a retry. */
    action: (@Composable () -> Unit)? = null,
) {
    val theme = AppTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = title,
                modifier = Modifier.weight(1f),
                style = TextStyle(
                    color = theme.colors.card.text,
                    fontFamily = theme.typefaces.body,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            action?.invoke()
        }
        rows.forEach { row ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (row.label != null) {
                    BasicText(
                        text = row.label,
                        style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
                    )
                }
                BasicText(
                    text = row.value,
                    style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        TestSectionCard(
            title = "Result",
            rows = listOf(TestRow(label = "query", value = "daft punk"), TestRow(label = null, value = "Plays a song")),
            action = { RetryIconButton(onClick = {}) },
        )
    }
}
