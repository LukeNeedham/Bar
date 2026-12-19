package com.lukeneedham.bar.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.VoiceSessionState
import kotlinx.coroutines.delay

/**
 * The bar drawn over the system's navigation bar: the most recent apps other than the one on screen, from the left edge, and the
 * search button (the circle) on the right. While searching, the whole bar is one scrolling line of the matching apps instead.
 * Stateless: [state] in, [callbacks] out. It is black and white whatever the app theme, since it stands in for the system's bar.
 */
@Composable
fun NavBarContent(state: NavBarState, callbacks: NavBarCallbacks, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.current.navBar),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppButtons(state, callbacks, Modifier.weight(1f).fillMaxHeight())
        if (state.callOngoing) {
            NavBarButton(onClick = callbacks.onCall, description = stringResource(R.string.nav_call)) {
                Image(painterResource(R.drawable.ic_nav_call), null, colorFilter = ColorFilter.tint(AppTheme.current.navBarCall), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
        val circleTint = if (state.voice == VoiceSessionState.Listening || state.voice == VoiceSessionState.Recording) AppTheme.current.navBarListening else AppTheme.current.onNavBar
        NavBarButton(
            onClick = callbacks.onCircleTap,
            onLongPress = { callbacks.onCircleLongPress() },
            description = stringResource(R.string.nav_search),
            modifier = Modifier.alpha(if (state.voice == VoiceSessionState.Working) 0.5f else 1f),
        ) {
            Image(painterResource(R.drawable.ic_nav_search), null, colorFilter = ColorFilter.tint(circleTint), modifier = Modifier.padding(10.dp).fillMaxSize())
        }
    }
}

/**
 * The apps along the bar: the recent apps, or the matches while searching. One list for both, keyed by app, so changing over to the search
 * is an animation and not a swap: the icons that stay gain their colours and the new ones slide in from the right, while the ones that
 * go fade out and the rest move over. Only an app that the list gains after the first frame slides in, and only for a moment after the
 * list changed: an app that scrolling brings into view is not new and stays where it is.
 */
@Composable
private fun AppButtons(state: NavBarState, callbacks: NavBarCallbacks, modifier: Modifier) {
    val shown = (state.results ?: state.apps).distinctBy { it.packageName }
    val names = shown.map { it.packageName }
    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        settled = true
    }
    val previous = remember { PreviousNames() }
    val gained = remember(names) { if (settled) names.toSet() - previous.names else emptySet() }
    SideEffect { previous.names = names.toSet() }
    var expired by remember(names) { mutableStateOf(false) }
    LaunchedEffect(names) {
        delay(NewAppMs)
        expired = true
    }
    LazyRow(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        userScrollEnabled = state.searching,
    ) {
        itemsIndexed(shown, key = { _, app -> app.packageName }) { index, app ->
            NavBarAppButton(
                app = app,
                grayscale = !state.searching,
                marked = state.markFirst && index == 0,
                onClick = { if (state.searching) callbacks.onResult(app) else callbacks.onApp(app) },
                onLongPress = { left -> if (state.searching) callbacks.onResultLongPress(app, left) else callbacks.onAppLongPress(app, left) },
                modifier = Modifier.animateItem(),
                slidesIn = !expired && app.packageName in gained,
            )
        }
    }
}

/** The apps of the list before the one drawn now, to tell which are new. Not state: nothing draws from it. */
private class PreviousNames(var names: Set<String> = emptySet())

/** How long an app counts as new after the list gained it, which is the time it takes to slide in and then some. */
private const val NewAppMs = 600L

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun Preview() {
    AppTheme { NavBarContent(NavBarState(apps = NavBarMockData.apps), NavBarCallbacks()) }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewSearching() {
    AppTheme { NavBarContent(NavBarState(results = NavBarMockData.apps.reversed(), markFirst = true), NavBarCallbacks()) }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewVoice() {
    AppTheme {
        NavBarContent(NavBarState(apps = NavBarMockData.apps, voice = VoiceSessionState.Listening, callOngoing = true), NavBarCallbacks())
    }
}
