package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_cleaned_normalized
import com.lukeneedham.bar.generated.resources.voice_test_cleaned_polite
import com.lukeneedham.bar.generated.resources.voice_test_cleaned_text
import com.lukeneedham.bar.generated.resources.voice_test_cleaned_title
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** What was cleaned off the transcript: the normalised text, the polite words taken out (when there were any) and what is matched. */
@Composable
internal fun CleanedCard(normalized: String, politeRemoved: List<String>, text: String, modifier: Modifier = Modifier) {
    val rows = mutableListOf(TestRow(stringResource(Res.string.voice_test_cleaned_normalized), normalized))
    if (politeRemoved.isNotEmpty()) {
        rows += TestRow(stringResource(Res.string.voice_test_cleaned_polite), politeRemoved.joinToString())
    }
    rows += TestRow(stringResource(Res.string.voice_test_cleaned_text), text)
    TestSectionCard(title = stringResource(Res.string.voice_test_cleaned_title), rows = rows, modifier = modifier)
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        CleanedCard(
            normalized = "please play dog days are over by florence and the machine",
            politeRemoved = listOf("please"),
            text = "play dog days are over by florence and the machine",
        )
    }
}

@Preview
@Composable
private fun PreviewNothingRemoved() {
    AppTheme { CleanedCard(normalized = "next song", politeRemoved = emptyList(), text = "next song") }
}
