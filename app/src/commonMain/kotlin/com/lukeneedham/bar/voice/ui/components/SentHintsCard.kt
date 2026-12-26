package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_hints_none
import com.lukeneedham.bar.generated.resources.voice_test_hints_title
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** The hints that the listening sent to the engine; a line saying so when it sent none. */
@Composable
internal fun SentHintsCard(sentHints: List<String>, modifier: Modifier = Modifier) {
    TestSectionCard(
        title = stringResource(Res.string.voice_test_hints_title),
        rows = listOf(
            TestRow(
                label = null,
                value = if (sentHints.isEmpty()) stringResource(Res.string.voice_test_hints_none) else sentHints.joinToString(", "),
            ),
        ),
        modifier = modifier,
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SentHintsCard(sentHints = listOf("Florence", "Daft Punk", "Dog Days Are Over")) }
}

@Preview
@Composable
private fun PreviewNone() {
    AppTheme { SentHintsCard(sentHints = emptyList()) }
}

@Preview
@Composable
private fun PreviewMany() {
    AppTheme { SentHintsCard(sentHints = List(30) { "Artist number $it" }) }
}
