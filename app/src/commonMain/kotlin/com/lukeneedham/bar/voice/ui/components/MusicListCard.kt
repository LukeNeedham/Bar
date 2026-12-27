package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.music_taste_none
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** A titled list of lines of the user's music; "Nothing yet" when there are none. */
@Composable
internal fun MusicListCard(title: String, lines: List<String>, modifier: Modifier = Modifier) {
    val rows = if (lines.isEmpty()) {
        listOf(TestRow(label = null, value = stringResource(Res.string.music_taste_none)))
    } else {
        lines.mapIndexed { index, line -> TestRow(label = (index + 1).toString(), value = line) }
    }
    TestSectionCard(title = title, rows = rows, modifier = modifier)
}

@Preview
@Composable
private fun Preview() {
    AppTheme { MusicListCard(title = "Top artists", lines = listOf("Romeo Santos", "Rosalía", "Marco Borsato")) }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme { MusicListCard(title = "Recently played", lines = emptyList()) }
}

@Preview
@Composable
private fun PreviewLong() {
    AppTheme {
        MusicListCard(title = "Top songs", lines = listOf("A very long title of a song that does not fit on one line of the phone - An artist with a long name too"))
    }
}
