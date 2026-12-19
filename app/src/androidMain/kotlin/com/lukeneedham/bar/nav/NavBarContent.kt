package com.lukeneedham.bar.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.colorResource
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
            .background(colorResource(R.color.nav_bar_background)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val results = state.results
        if (results == null) {
            Row(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.apps.forEach { app ->
                    NavBarAppButton(app, grayscale = true, marked = false, onClick = { callbacks.onApp(app) }, onLongPress = { callbacks.onAppLongPress(app, it) })
                }
            }
        } else {
            Row(
                modifier = Modifier.weight(1f).fillMaxHeight().horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                results.forEachIndexed { index, app ->
                    NavBarAppButton(
                        app,
                        grayscale = false,
                        marked = state.markFirst && index == 0,
                        onClick = { callbacks.onResult(app) },
                        onLongPress = { callbacks.onResultLongPress(app, it) },
                    )
                }
            }
        }
        if (state.callOngoing) {
            NavBarButton(onClick = callbacks.onCall, description = stringResource(R.string.nav_call)) {
                Image(painterResource(R.drawable.ic_nav_call), null, colorFilter = ColorFilter.tint(CallGreen), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
        val circleTint = if (state.voice == VoiceSessionState.Listening || state.voice == VoiceSessionState.Recording) Color.Red else Color.White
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

private val CallGreen = Color(76, 217, 100)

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
