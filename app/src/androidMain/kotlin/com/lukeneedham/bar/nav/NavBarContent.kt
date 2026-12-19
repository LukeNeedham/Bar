package com.lukeneedham.bar.nav

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.VoiceSessionState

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
 * The apps along the bar: the recent apps, or the matches while searching, which scroll and keep their colours. Nothing animates while the
 * list changes (every key typed changes it, and an animation per key costs more than it gives); only opening the search fades the row in,
 * in place. The recent apps are few, so they are a plain row.
 */
@Composable
private fun AppButtons(state: NavBarState, callbacks: NavBarCallbacks, modifier: Modifier) {
    val results = state.results
    if (results == null) {
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            state.apps.distinctBy { it.packageName }.forEach { app ->
                NavBarAppButton(
                    app = app,
                    grayscale = true,
                    marked = false,
                    onClick = { callbacks.onApp(app) },
                    onLongPress = { left -> callbacks.onAppLongPress(app, left) },
                )
            }
        }
        return
    }
    // A new animation for each time the search opens, made in the same pass that shows the row, so it never shows whole for a frame first.
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) { fade.animateTo(1f, tween(FadeInMs)) }
    val shown = results.distinctBy { it.packageName }
    LazyRow(
        modifier = modifier.graphicsLayer { alpha = fade.value },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(shown, key = { _, app -> app.packageName }) { index, app ->
            NavBarAppButton(
                app = app,
                grayscale = false,
                marked = state.markFirst && index == 0,
                onClick = { callbacks.onResult(app) },
                onLongPress = { left -> callbacks.onResultLongPress(app, left) },
            )
        }
    }
}

private const val FadeInMs = 200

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
