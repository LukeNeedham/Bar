package com.lukeneedham.bar.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The search: the text typed so far above the app's own keyboard of letters, a spacebar and a backspace. There is no system keyboard and no
 * text input. The apps that match are shown in the bar below it; the square key beside the text, which shows its icon, opens the first of them.
 * Stateless: [state] in, [callbacks] out. It is black and white whatever the app theme, like the bar under it.
 */
@Composable
fun SearchPanelContent(state: SearchPanelState, callbacks: SearchPanelCallbacks, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.current.colors.navBar.background, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            // No side padding beyond 6dp: the close key's left edge is the left edge of the first letter's cell, and the app key's right edge the last's.
            .padding(start = 6.dp, top = 8.dp, end = 6.dp, bottom = 6.dp),
    ) {
        SearchFieldRow(state, callbacks)
        SearchKeyboard(callbacks)
    }
}

@Preview(widthDp = 360)
@Composable
private fun Preview() {
    AppTheme { SearchPanelContent(SearchPanelMockData.empty, SearchPanelCallbacks()) }
}

@Preview(widthDp = 360)
@Composable
private fun PreviewTyped() {
    AppTheme { SearchPanelContent(SearchPanelMockData.typed, SearchPanelCallbacks()) }
}

@Preview(widthDp = 360)
@Composable
private fun PreviewLongQuery() {
    AppTheme { SearchPanelContent(SearchPanelMockData.long, SearchPanelCallbacks()) }
}
