package com.lukeneedham.bar.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The row above the keyboard: the close key on the left, the query centred in a plate between, and the app key on the right, which shows the
 * icon of the best match (or "block" while there is nothing to open). The two keys are the same size, so the query is centred between them.
 */
@Composable
internal fun SearchFieldRow(state: SearchPanelState, callbacks: SearchPanelCallbacks, modifier: Modifier = Modifier) {
    val onNavBar = AppTheme.current.colors.navBar.content
    val match = state.firstMatch
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = 2.dp).height(SearchKeySize),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchKey(
            onClick = callbacks.onClose,
            modifier = Modifier.size(SearchKeySize),
            description = stringResource(R.string.search_close),
            plate = true,
        ) {
            Image(painterResource(R.drawable.ic_nav_close), null, colorFilter = ColorFilter.tint(onNavBar), modifier = Modifier.size(24.dp))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(onNavBar.copy(alpha = 0.235f), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            val typed = state.query.isNotEmpty()
            BasicText(
                text = if (typed) state.query else stringResource(R.string.search_hint),
                style = TextStyle(
                    color = if (typed) onNavBar else onNavBar.copy(alpha = 0.7f),
                    fontSize = 16.sp,
                    fontFamily = AppTheme.current.typefaces.body,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SearchKey(
            onClick = callbacks.onOpen,
            modifier = Modifier.size(SearchKeySize),
            description = match?.label ?: stringResource(R.string.search_no_match),
            plate = true,
        ) {
            if (match != null) {
                // The icon is drawn once, at the size of an icon in the bar, ahead of time (NavBarIcons): nothing is drawn here.
                Image(match.icon, null, modifier = Modifier.size(32.dp))
            } else {
                Image(painterResource(R.drawable.ic_nav_no_match), null, colorFilter = ColorFilter.tint(onNavBar), modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Preview(widthDp = 348)
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) { SearchFieldRow(SearchPanelMockData.typed, SearchPanelCallbacks()) }
    }
}

@Preview(widthDp = 348)
@Composable
private fun PreviewEmpty() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) { SearchFieldRow(SearchPanelMockData.empty, SearchPanelCallbacks()) }
    }
}
